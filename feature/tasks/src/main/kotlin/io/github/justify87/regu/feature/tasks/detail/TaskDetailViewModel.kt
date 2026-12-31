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
import io.github.justify87.regu.feature.tasks.TaskCompletions
import io.github.justify87.regu.feature.tasks.UndoableCompletion
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TaskDetailUiState {
    data object Loading : TaskDetailUiState

    data class Ready(
        val item: RankedTask,
        val history: List<LocalDate>,
        val undoable: UndoableCompletion? = null,
    ) : TaskDetailUiState
}

sealed interface TaskDetailAction {
    data class Complete(val task: Task) : TaskDetailAction

    data class Undo(val completion: UndoableCompletion) : TaskDetailAction

    data class UndoExpired(val completion: UndoableCompletion) : TaskDetailAction
}

@AssistedInject
class TaskDetailViewModel(
    @Assisted taskId: Long,
    repository: TaskRepository,
    today: Today,
    private val completions: TaskCompletions,
) : ViewModel() {
    val uiState: StateFlow<TaskDetailUiState> =
        combine(
            repository.tasks,
            today.observe(),
            repository.history(taskId),
            completions.undoable,
        ) { tasks, day, history, undoable ->
            val task = tasks.find { it.id == taskId } ?: return@combine TaskDetailUiState.Loading
            TaskDetailUiState.Ready(RankedTask(task, task.urgencyOn(day)), history, undoable)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskDetailUiState.Loading)

    fun onAction(action: TaskDetailAction) {
        when (action) {
            is TaskDetailAction.Complete -> viewModelScope.launch { completions.complete(action.task) }
            is TaskDetailAction.Undo -> viewModelScope.launch { completions.undo(action.completion) }
            is TaskDetailAction.UndoExpired -> completions.expire(action.completion)
        }
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey
    @ContributesIntoMap(AppScope::class)
    fun interface Factory : ManualViewModelAssistedFactory {
        fun create(taskId: Long): TaskDetailViewModel
    }
}
