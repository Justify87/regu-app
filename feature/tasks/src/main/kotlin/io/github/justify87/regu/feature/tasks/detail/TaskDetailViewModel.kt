package io.github.justify87.regu.feature.tasks.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import io.github.justify87.regu.core.domain.RankedTask
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.urgencyOn
import io.github.justify87.regu.feature.tasks.TaskUndo
import io.github.justify87.regu.feature.tasks.Undoable
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TaskDetailUiState {
    data object Loading : TaskDetailUiState

    /** Beim Öffnen schon weg, etwa nach einem Neustart der App. */
    data object Gone : TaskDetailUiState

    data class Ready(
        val item: RankedTask,
        val history: List<LocalDate>,
        val undoable: Undoable? = null,
        val deleted: Boolean = false,
    ) : TaskDetailUiState
}

sealed interface TaskDetailAction {
    data class Complete(val task: Task) : TaskDetailAction

    data class Delete(val task: Task) : TaskDetailAction

    data class Undo(val step: Undoable) : TaskDetailAction

    data class UndoExpired(val step: Undoable) : TaskDetailAction
}

@AssistedInject
class TaskDetailViewModel(
    @Assisted taskId: Long,
    repository: TaskRepository,
    today: Today,
    private val undo: TaskUndo,
) : ViewModel() {
    val uiState: StateFlow<TaskDetailUiState> =
        combine(
            repository.tasks,
            today.observe(),
            repository.history(taskId),
            undo.undoable,
        ) { tasks, day, history, undoable ->
            val task = tasks.find { it.id == taskId } ?: return@combine null
            TaskDetailUiState.Ready(RankedTask(task, task.urgencyOn(day)), history, undoable)
        }.scan<TaskDetailUiState.Ready?, TaskDetailUiState>(TaskDetailUiState.Loading) { last, next ->
            // Nach dem Löschen bleibt der Inhalt stehen, bis der Bildschirm ausgeblendet ist.
            next ?: (last as? TaskDetailUiState.Ready)?.copy(deleted = true) ?: TaskDetailUiState.Gone
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskDetailUiState.Loading)

    fun onAction(action: TaskDetailAction) {
        when (action) {
            is TaskDetailAction.Complete -> viewModelScope.launch { undo.complete(action.task) }
            is TaskDetailAction.Delete -> viewModelScope.launch { undo.delete(action.task) }
            is TaskDetailAction.Undo -> viewModelScope.launch { undo.undo(action.step) }
            is TaskDetailAction.UndoExpired -> undo.expire(action.step)
        }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(taskId: Long): TaskDetailViewModel
    }
}
