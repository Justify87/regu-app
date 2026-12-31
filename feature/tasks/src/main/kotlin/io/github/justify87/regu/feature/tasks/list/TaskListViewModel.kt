package io.github.justify87.regu.feature.tasks.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.RankedTask
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRecord
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.categories
import io.github.justify87.regu.core.domain.rankedOn
import io.github.justify87.regu.feature.tasks.TaskUndo
import io.github.justify87.regu.feature.tasks.Undoable
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    /**
     * [tasks] sind die angezeigten Aufgaben, [total] zählt auch die weggefilterten.
     * [editTask] soll sich einmal zum Bearbeiten öffnen.
     */
    data class Ready(
        val today: LocalDate,
        val tasks: List<RankedTask>,
        val total: Int = tasks.size,
        val categories: List<String> = emptyList(),
        val category: String? = null,
        val undoable: Undoable? = null,
        val pendingImport: List<TaskRecord>? = null,
        val notice: BackupNotice? = null,
        val editTask: Long? = null,
    ) : TaskListUiState {
        val overdue: Int get() = tasks.count { it.urgency.overdueDays > 0 }
        val dueToday: Int get() = tasks.count { it.urgency.overdueDays == 0L }
    }
}

/** Ergebnis einer Sicherung, einmal kurz eingeblendet. */
sealed interface BackupNotice {
    data class Exported(val count: Int) : BackupNotice

    data class Imported(val count: Int) : BackupNotice

    data object ExportFailed : BackupNotice

    data object Unreadable : BackupNotice

    data object TooNew : BackupNotice

    data object NoTasks : BackupNotice
}

sealed interface TaskListAction {
    data class Complete(val task: Task) : TaskListAction

    /** Haken zurücknehmen. Ist er der einzige Eintrag, öffnet sich stattdessen das Bearbeiten. */
    data class Uncomplete(val task: Task) : TaskListAction

    data object EditOpened : TaskListAction

    data class Undo(val step: Undoable) : TaskListAction

    data class UndoExpired(val step: Undoable) : TaskListAction

    /** `null` zeigt alle. */
    data class Filter(val category: String?) : TaskListAction

    data class Export(val file: String) : TaskListAction

    data class ReadBackup(val file: String) : TaskListAction

    data class Import(val replace: Boolean) : TaskListAction

    data object CancelImport : TaskListAction

    data object NoticeShown : TaskListAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class TaskListViewModel(
    private val repository: TaskRepository,
    today: Today,
    private val undo: TaskUndo,
    private val backup: Backup,
) : ViewModel() {
    private data class Local(
        val category: String? = null,
        val pendingImport: List<TaskRecord>? = null,
        val notice: BackupNotice? = null,
        val editTask: Long? = null,
    )

    private val local = MutableStateFlow(Local())

    val uiState: StateFlow<TaskListUiState> =
        combine(repository.tasks, today.observe(), undo.undoable, local) { tasks, day, undoable, local ->
            val categories = tasks.categories()
            // Verschwindet die gewählte Kategorie, sind wieder alle Aufgaben zu sehen.
            val category = local.category?.takeIf { it in categories }
            TaskListUiState.Ready(
                today = day,
                tasks = tasks.filter { category == null || it.category == category }.rankedOn(day),
                total = tasks.size,
                categories = categories,
                category = category,
                undoable = undoable,
                pendingImport = local.pendingImport,
                notice = local.notice,
                editTask = local.editTask,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskListUiState.Loading)

    fun onAction(action: TaskListAction) {
        when (action) {
            is TaskListAction.Complete -> viewModelScope.launch { undo.complete(action.task) }
            is TaskListAction.Uncomplete -> viewModelScope.launch { uncomplete(action.task) }
            TaskListAction.EditOpened -> local.update { it.copy(editTask = null) }
            is TaskListAction.Undo -> viewModelScope.launch { undo.undo(action.step) }
            is TaskListAction.UndoExpired -> undo.expire(action.step)
            is TaskListAction.Filter -> local.update { it.copy(category = action.category) }
            is TaskListAction.Export -> viewModelScope.launch { export(action.file) }
            is TaskListAction.ReadBackup -> viewModelScope.launch { readBackup(action.file) }
            is TaskListAction.Import -> confirmImport(action.replace)
            TaskListAction.CancelImport -> local.update { it.copy(pendingImport = null) }
            TaskListAction.NoticeShown -> notify(null)
        }
    }

    private suspend fun uncomplete(task: Task) {
        if (!undo.uncomplete(task)) local.update { it.copy(editTask = task.id) }
    }

    private fun notify(notice: BackupNotice?) = local.update { it.copy(notice = notice) }

    private suspend fun export(file: String) {
        val count = backup.export(file)
        notify(if (count == null) BackupNotice.ExportFailed else BackupNotice.Exported(count))
    }

    private suspend fun readBackup(file: String) {
        when (val content = backup.read(file)) {
            BackupContent.Unreadable -> notify(BackupNotice.Unreadable)
            BackupContent.TooNew -> notify(BackupNotice.TooNew)
            is BackupContent.Tasks -> when {
                content.tasks.isEmpty() -> notify(BackupNotice.NoTasks)
                // In der leeren App machen Ersetzen und Hinzufügen keinen Unterschied.
                repository.tasks.first().isEmpty() -> import(content.tasks, replace = false)
                else -> local.update { it.copy(pendingImport = content.tasks) }
            }
        }
    }

    private fun confirmImport(replace: Boolean) {
        val tasks = local.value.pendingImport ?: return
        local.update { it.copy(pendingImport = null) } // Doppeltes Antippen importiert nur einmal.
        viewModelScope.launch { import(tasks, replace) }
    }

    private suspend fun import(tasks: List<TaskRecord>, replace: Boolean) {
        backup.import(tasks, replace)
        undo.clear()
        local.update { it.copy(category = null, notice = BackupNotice.Imported(tasks.size)) }
    }
}
