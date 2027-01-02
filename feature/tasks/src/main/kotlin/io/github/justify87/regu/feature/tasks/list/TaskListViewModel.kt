package io.github.justify87.regu.feature.tasks.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.PlannedDay
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.TestMode
import io.github.justify87.regu.core.domain.TestModeState
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.categories
import io.github.justify87.regu.core.domain.planFrom
import io.github.justify87.regu.feature.tasks.LastStep
import io.github.justify87.regu.feature.tasks.TaskUndo
import io.github.justify87.regu.feature.tasks.icons.AppIcons
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    /** [days] sind die Registerkarten, heute zuerst. */
    data class Ready(
        val today: LocalDate,
        val days: List<PlannedDay>,
        val hasTasks: Boolean,
        val categories: List<String> = emptyList(),
        val category: String? = null,
        val lastStep: LastStep? = null,
        val colors: TaskColors = TaskColors(),
        /** Die automatische Sicherung ging schief, und der Nutzer weiß es noch nicht. */
        val backupFailed: Boolean = false,
        /** Nur während einer Pause: der Tag, an dem es weitergeht. */
        val pausedUntil: LocalDate? = null,
        val icons: AppIcons = AppIcons(),
        /** Zu sehen sind Beispielaufgaben, nicht die eigenen. */
        val testMode: TestModeState = TestModeState(),
    ) : TaskListUiState
}

sealed interface TaskListAction {
    data class Complete(val task: Task) : TaskListAction

    /** Den heutigen Haken zurücknehmen. */
    data class Uncomplete(val task: Task) : TaskListAction

    data class Undo(val step: LastStep) : TaskListAction

    data class UndoExpired(val step: LastStep) : TaskListAction

    /** `null` zeigt alle. */
    data class Filter(val category: String?) : TaskListAction

    data object BackupFailureSeen : TaskListAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class TaskListViewModel(
    repository: TaskRepository,
    today: Today,
    settings: Settings,
    private val undo: TaskUndo,
    private val autoBackup: AutoBackup,
    testMode: TestMode,
) : ViewModel() {
    private val chosenCategory = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TaskListUiState> =
        combine(
            repository.tasks,
            today.observe(),
            settings.current,
            undo.lastStep,
            chosenCategory,
        ) { tasks, day, settings, lastStep, chosen ->
            val categories = tasks.categories()
            // Verschwindet die gewählte Kategorie, sind wieder alle Aufgaben zu sehen.
            // Was gerade gespeichert wurde, darf der Filter nicht verstecken.
            val hidden = lastStep is LastStep.Saved && lastStep.category != chosen
            val category = chosen?.takeIf { it in categories && !hidden }
            TaskListUiState.Ready(
                today = day,
                days = tasks.filter { category == null || it.category == category }
                    .planFrom(day, settings.daysAhead, settings.showDone, settings.taskColors.fixedDays, settings.pauses),
                hasTasks = tasks.isNotEmpty(),
                categories = categories,
                category = category,
                lastStep = lastStep,
                colors = settings.taskColors,
                pausedUntil = settings.pauses.find { day in it }?.until,
                icons = AppIcons(settings.iconStyle),
            )
        }.combine(autoBackup.state) { ready, backup ->
            ready.copy(backupFailed = backup.failed && !backup.failureSeen)
        }.combine(repository.looks) { ready, looks ->
            ready.copy(icons = ready.icons.copy(looks = looks))
        }.combine(testMode.state) { ready, test ->
            // Die automatische Sicherung ruht so lange, ihr Fehler meldet sich danach.
            ready.copy(testMode = test, backupFailed = ready.backupFailed && !test.on)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskListUiState.Loading)

    fun onAction(action: TaskListAction) {
        when (action) {
            is TaskListAction.Complete -> viewModelScope.launch { undo.complete(action.task) }
            is TaskListAction.Uncomplete -> viewModelScope.launch { undo.uncomplete(action.task) }
            is TaskListAction.Undo -> viewModelScope.launch { undo.undo(action.step) }
            is TaskListAction.UndoExpired -> undo.expire(action.step)
            is TaskListAction.Filter -> chosenCategory.value = action.category
            TaskListAction.BackupFailureSeen -> viewModelScope.launch { autoBackup.failureSeen() }
        }
    }
}
