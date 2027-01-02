package io.github.justify87.regu.feature.tasks.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.afterPauses
import io.github.justify87.regu.core.domain.categories
import io.github.justify87.regu.core.domain.firstDue
import io.github.justify87.regu.feature.tasks.LastStep
import io.github.justify87.regu.feature.tasks.TaskUndo
import io.github.justify87.regu.feature.tasks.icons.AppIcons
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface EditTaskUiState {
    data object Loading : EditTaskUiState

    /** [task] ist `null` beim Anlegen. Bei [finished] schließt sich die Seite. */
    data class Ready(
        val today: LocalDate,
        val task: Task?,
        val categories: List<String>,
        /** Darf der Name den Rhythmus vorschlagen? */
        val readNames: Boolean = true,
        val icons: AppIcons = AppIcons(),
        val finished: Boolean = false,
    ) : EditTaskUiState
}

sealed interface EditTaskAction {
    data class Save(val input: TaskInput) : EditTaskAction

    data object Delete : EditTaskAction
}

@AssistedInject
class EditTaskViewModel(
    @Assisted private val taskId: Long?,
    private val repository: TaskRepository,
    today: Today,
    settings: Settings,
    private val undo: TaskUndo,
) : ViewModel() {
    private val saved = MutableStateFlow(false)
    private var saving = false

    val uiState: StateFlow<EditTaskUiState> =
        combine(today.observe(), repository.tasks, settings.current, repository.looks, saved) { day, tasks, settings, looks, saved ->
            val task = tasks.find { it.id == taskId }?.afterPauses(settings.pauses, day)
            val missing = taskId != null && task == null
            EditTaskUiState.Ready(day, task, tasks.categories(), settings.readNames, AppIcons(settings.iconStyle, looks), finished = saved || missing)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EditTaskUiState.Loading)

    fun onAction(action: EditTaskAction) {
        when (action) {
            is EditTaskAction.Save -> save(action.input)
            EditTaskAction.Delete -> delete()
        }
    }

    /** Ohne neue Regel bleibt der Termin, dann muss die Liste auch nirgends hinspringen. */
    private fun save(input: TaskInput) {
        val title = input.title.trim()
        if (saving || title.isEmpty() || taskId == null && input.rule == null) return
        saving = true // Doppeltes Antippen legt nur eine Aufgabe an.
        viewModelScope.launch {
            val clean = input.copy(
                title = title,
                category = knownCategory(input.category),
                note = input.note?.trim()?.ifEmpty { null },
            )
            val lastDone = repository.tasks.first().find { it.id == taskId }?.lastDone
            if (taskId == null) repository.add(clean) else repository.update(taskId, clean)
            undo.announce(LastStep.Saved(title, clean.rule?.firstDue(lastDone), clean.category, isNew = taskId == null))
            saved.value = true
        }
    }

    /** Ist die Aufgabe weg, schließt sich die Seite von selbst. */
    private fun delete() {
        val task = (uiState.value as? EditTaskUiState.Ready)?.task ?: return
        viewModelScope.launch { undo.delete(task) }
    }

    /** "haushalt" landet bei "Haushalt", statt eine zweite Kategorie anzulegen. */
    private suspend fun knownCategory(name: String?): String? {
        val clean = name?.trim()?.ifEmpty { null } ?: return null
        val others = repository.tasks.first().filter { it.id != taskId }
        return others.categories().find { it.equals(clean, ignoreCase = true) } ?: clean
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(taskId: Long?): EditTaskViewModel
    }
}
