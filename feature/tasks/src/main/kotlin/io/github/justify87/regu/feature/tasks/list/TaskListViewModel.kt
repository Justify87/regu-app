package io.github.justify87.regu.feature.tasks.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    data class Ready(val tasks: List<Task>) : TaskListUiState
}

sealed interface TaskListAction {
    data class AddTask(val title: String) : TaskListAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class TaskListViewModel(private val repository: TaskRepository) : ViewModel() {
    val uiState: StateFlow<TaskListUiState> =
        repository.tasks
            .map(TaskListUiState::Ready)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskListUiState.Loading)

    fun onAction(action: TaskListAction) {
        when (action) {
            is TaskListAction.AddTask -> addTask(action.title.trim())
        }
    }

    private fun addTask(title: String) {
        if (title.isEmpty()) return
        viewModelScope.launch { repository.add(title) }
    }
}
