package io.github.justify87.regu.feature.tasks.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [today] ist kurz `null`, bis der Kalendertag bekannt ist. */
data class AddTaskUiState(val today: LocalDate? = null, val saved: Boolean = false)

sealed interface AddTaskAction {
    data class Save(val title: String, val intervalDays: Int, val lastDone: LocalDate) : AddTaskAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class AddTaskViewModel(private val repository: TaskRepository, today: Today) : ViewModel() {
    private val saved = MutableStateFlow(false)
    private var saving = false

    val uiState: StateFlow<AddTaskUiState> = combine(today.observe(), saved, ::AddTaskUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AddTaskUiState())

    fun onAction(action: AddTaskAction) {
        when (action) {
            is AddTaskAction.Save -> save(action)
        }
    }

    private fun save(action: AddTaskAction.Save) {
        val title = action.title.trim()
        if (saving || title.isEmpty() || action.intervalDays < 1) return
        saving = true // Doppeltes Antippen legt nur eine Aufgabe an.
        viewModelScope.launch {
            repository.add(title, action.intervalDays, action.lastDone)
            saved.value = true
        }
    }
}
