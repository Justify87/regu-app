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
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    data class Ready(
        val tasks: List<RankedTask>,
        val history: TaskHistory? = null,
        val undoable: UndoableCompletion? = null,
    ) : TaskListUiState
}

data class TaskHistory(val title: String, val days: List<LocalDate>)

/** Das letzte Abhaken, solange es sich zurücknehmen lässt. */
data class UndoableCompletion(val completionId: Long, val title: String)

sealed interface TaskListAction {
    data class AddTask(val title: String, val intervalDays: Int, val daysAgo: Int) : TaskListAction

    data class Complete(val task: Task) : TaskListAction

    data class Undo(val completion: UndoableCompletion) : TaskListAction

    data class UndoExpired(val completion: UndoableCompletion) : TaskListAction

    data class ShowHistory(val task: Task) : TaskListAction

    data object HideHistory : TaskListAction
}

@OptIn(ExperimentalCoroutinesApi::class)
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class TaskListViewModel(
    private val repository: TaskRepository,
    private val today: Today,
) : ViewModel() {
    private val undoable = MutableStateFlow<UndoableCompletion?>(null)
    private val historyOf = MutableStateFlow<Task?>(null)

    private val history: Flow<TaskHistory?> = historyOf.flatMapLatest { task ->
        if (task == null) flowOf(null) else repository.history(task.id).map { TaskHistory(task.title, it) }
    }

    val uiState: StateFlow<TaskListUiState> =
        combine(repository.tasks, today.observe(), history, undoable) { tasks, day, history, undoable ->
            TaskListUiState.Ready(tasks.rankedOn(day), history, undoable)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskListUiState.Loading)

    fun onAction(action: TaskListAction) {
        when (action) {
            is TaskListAction.AddTask -> addTask(action)
            is TaskListAction.Complete -> complete(action.task)
            is TaskListAction.Undo -> {
                expire(action.completion)
                viewModelScope.launch { repository.undo(action.completion.completionId) }
            }
            is TaskListAction.UndoExpired -> expire(action.completion)
            is TaskListAction.ShowHistory -> historyOf.value = action.task
            TaskListAction.HideHistory -> historyOf.value = null
        }
    }

    private fun addTask(action: TaskListAction.AddTask) {
        val title = action.title.trim()
        if (title.isEmpty() || action.intervalDays < 1 || action.daysAgo < 0) return
        viewModelScope.launch {
            val lastDone = today.observe().first().minusDays(action.daysAgo.toLong())
            repository.add(title, action.intervalDays, lastDone)
        }
    }

    private fun complete(task: Task) {
        viewModelScope.launch {
            val id = repository.complete(task.id, today.observe().first()) ?: return@launch
            undoable.value = UndoableCompletion(id, task.title)
        }
    }

    /** Nur das genannte Abhaken vergessen, nicht ein inzwischen neueres. */
    private fun expire(completion: UndoableCompletion) =
        undoable.update { if (it == completion) null else it }
}
