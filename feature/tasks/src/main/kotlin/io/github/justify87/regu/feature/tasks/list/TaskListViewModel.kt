package io.github.justify87.regu.feature.tasks.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.RankedTask
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.rankedOn
import io.github.justify87.regu.feature.tasks.TaskCompletions
import io.github.justify87.regu.feature.tasks.UndoableCompletion
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    data class Ready(
        val tasks: List<RankedTask>,
        val undoable: UndoableCompletion? = null,
    ) : TaskListUiState {
        val overdue: Int get() = tasks.count { it.urgency.overdueDays > 0 }
        val dueToday: Int get() = tasks.count { it.urgency.overdueDays == 0L }
    }
}

sealed interface TaskListAction {
    data class Complete(val task: Task) : TaskListAction

    data class Undo(val completion: UndoableCompletion) : TaskListAction

    data class UndoExpired(val completion: UndoableCompletion) : TaskListAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class TaskListViewModel(
    repository: TaskRepository,
    today: Today,
    private val completions: TaskCompletions,
) : ViewModel() {
    val uiState: StateFlow<TaskListUiState> =
        combine(repository.tasks, today.observe(), completions.undoable) { tasks, day, undoable ->
            TaskListUiState.Ready(tasks.rankedOn(day), undoable)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskListUiState.Loading)

    fun onAction(action: TaskListAction) {
        when (action) {
            is TaskListAction.Complete -> viewModelScope.launch { completions.complete(action.task) }
            is TaskListAction.Undo -> viewModelScope.launch { completions.undo(action.completion) }
            is TaskListAction.UndoExpired -> completions.expire(action.completion)
        }
    }
}
