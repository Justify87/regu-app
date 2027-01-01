package io.github.justify87.regu.feature.tasks.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.categories
import io.github.justify87.regu.feature.tasks.LastStep
import io.github.justify87.regu.feature.tasks.TaskUndo
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CategoriesUiState {
    data object Loading : CategoriesUiState

    /** [categories]: Name und Zahl der Aufgaben, nach Name sortiert. */
    data class Ready(val today: LocalDate, val categories: Map<String, Int>, val lastStep: LastStep?) : CategoriesUiState
}

sealed interface CategoriesAction {
    /** Gibt es [to] schon, auch anders groß geschrieben, werden beide eine. */
    data class Rename(val from: String, val to: String) : CategoriesAction

    /** Die Aufgaben bleiben, nur ohne Kategorie. */
    data class Remove(val name: String) : CategoriesAction

    data class Undo(val step: LastStep) : CategoriesAction

    data class UndoExpired(val step: LastStep) : CategoriesAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CategoriesViewModel(repository: TaskRepository, today: Today, private val undo: TaskUndo) : ViewModel() {
    val uiState: StateFlow<CategoriesUiState> =
        combine(repository.tasks, today.observe(), undo.lastStep) { tasks, day, lastStep ->
            CategoriesUiState.Ready(day, tasks.categories().associateWith { name -> tasks.count { it.category == name } }, lastStep)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoriesUiState.Loading)

    fun onAction(action: CategoriesAction) {
        viewModelScope.launch {
            when (action) {
                is CategoriesAction.Rename -> undo.changeCategory(action.from, action.to)
                is CategoriesAction.Remove -> undo.changeCategory(action.name, null)
                is CategoriesAction.Undo -> undo.undo(action.step)
                is CategoriesAction.UndoExpired -> undo.expire(action.step)
            }
        }
    }
}
