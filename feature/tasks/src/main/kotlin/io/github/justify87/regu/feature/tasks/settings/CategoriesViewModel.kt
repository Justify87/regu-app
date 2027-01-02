package io.github.justify87.regu.feature.tasks.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.categories
import io.github.justify87.regu.feature.tasks.LastStep
import io.github.justify87.regu.feature.tasks.TaskUndo
import io.github.justify87.regu.feature.tasks.icons.AppIcons
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CategoriesUiState {
    data object Loading : CategoriesUiState

    /** [categories]: Name und Zahl der Aufgaben, nach Name sortiert. */
    data class Ready(val today: LocalDate, val categories: Map<String, Int>, val lastStep: LastStep?, val icons: AppIcons = AppIcons()) : CategoriesUiState
}

sealed interface CategoriesAction {
    /** Gibt es [to] schon, auch anders groß geschrieben, werden beide eine. [look] gilt nur mit [newLook]. */
    data class Save(val from: String, val to: String, val look: CategoryLook?, val newLook: Boolean) : CategoriesAction

    /** Die Aufgaben bleiben, nur ohne Kategorie. */
    data class Remove(val name: String) : CategoriesAction

    data class Undo(val step: LastStep) : CategoriesAction

    data class UndoExpired(val step: LastStep) : CategoriesAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CategoriesViewModel(repository: TaskRepository, today: Today, settings: Settings, private val undo: TaskUndo) : ViewModel() {
    val uiState: StateFlow<CategoriesUiState> =
        combine(repository.tasks, repository.looks, today.observe(), settings.current, undo.lastStep) { tasks, looks, day, settings, lastStep ->
            val counted = tasks.categories().associateWith { name -> tasks.count { it.category == name } }
            CategoriesUiState.Ready(day, counted, lastStep, AppIcons(settings.iconStyle, looks))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoriesUiState.Loading)

    fun onAction(action: CategoriesAction) {
        viewModelScope.launch {
            when (action) {
                is CategoriesAction.Save -> undo.changeCategory(action.from, action.to, action.look, action.newLook)
                is CategoriesAction.Remove -> undo.changeCategory(action.name, null)
                is CategoriesAction.Undo -> undo.undo(action.step)
                is CategoriesAction.UndoExpired -> undo.expire(action.step)
            }
        }
    }
}
