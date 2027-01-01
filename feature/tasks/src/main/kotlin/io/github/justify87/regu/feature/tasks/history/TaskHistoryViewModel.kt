package io.github.justify87.regu.feature.tasks.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.feature.tasks.TaskUndo
import io.github.justify87.regu.feature.tasks.LastStep
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TaskHistoryUiState {
    data object Loading : TaskHistoryUiState

    /** Die Aufgabe gibt es nicht mehr. */
    data object Gone : TaskHistoryUiState

    data class Ready(
        val today: LocalDate,
        val title: String,
        val history: List<LocalDate>,
        val lastStep: LastStep? = null,
    ) : TaskHistoryUiState
}

sealed interface TaskHistoryAction {
    /** Ergänzt einen vergessenen Tag. */
    data class Backfill(val day: LocalDate) : TaskHistoryAction

    data class Undo(val step: LastStep) : TaskHistoryAction

    data class UndoExpired(val step: LastStep) : TaskHistoryAction
}

@AssistedInject
class TaskHistoryViewModel(
    @Assisted private val taskId: Long,
    repository: TaskRepository,
    today: Today,
    private val undo: TaskUndo,
) : ViewModel() {
    val uiState: StateFlow<TaskHistoryUiState> =
        combine(
            repository.tasks,
            today.observe(),
            repository.history(taskId),
            undo.lastStep,
        ) { tasks, day, history, lastStep ->
            val task = tasks.find { it.id == taskId } ?: return@combine TaskHistoryUiState.Gone
            TaskHistoryUiState.Ready(day, task.title, history, lastStep)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskHistoryUiState.Loading)

    fun onAction(action: TaskHistoryAction) {
        when (action) {
            is TaskHistoryAction.Backfill -> backfill(action.day)
            is TaskHistoryAction.Undo -> viewModelScope.launch { undo.undo(action.step) }
            is TaskHistoryAction.UndoExpired -> undo.expire(action.step)
        }
    }

    private fun backfill(day: LocalDate) {
        val title = (uiState.value as? TaskHistoryUiState.Ready)?.title ?: return
        viewModelScope.launch { undo.backfill(taskId, title, day) }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(taskId: Long): TaskHistoryViewModel
    }
}
