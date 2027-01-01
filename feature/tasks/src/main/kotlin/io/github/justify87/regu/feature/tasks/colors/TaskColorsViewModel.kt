package io.github.justify87.regu.feature.tasks.colors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.TaskColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TaskColorsUiState {
    data object Loading : TaskColorsUiState

    /** [replaced]: der Stand, bevor eigene Farben durch neue ersetzt wurden. */
    data class Ready(val colors: TaskColors, val replaced: TaskColors? = null) : TaskColorsUiState
}

sealed interface TaskColorsAction {
    data class Change(val change: (TaskColors) -> TaskColors) : TaskColorsAction

    /** Die ersetzten eigenen Farben zurückholen. */
    data object Undo : TaskColorsAction

    data object UndoExpired : TaskColorsAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class TaskColorsViewModel(private val settings: Settings) : ViewModel() {
    /** Was auf dieser Seite zuletzt eingestellt wurde. Ein Regler ändert sich schneller, als gespeichert werden kann. */
    private val latest = MutableStateFlow<TaskColors?>(null)
    private val replaced = MutableStateFlow<TaskColors?>(null)
    private var saving: Job? = null

    val uiState: StateFlow<TaskColorsUiState> =
        combine(settings.current, latest, replaced) { stored, latest, replaced ->
            TaskColorsUiState.Ready(latest ?: stored.taskColors, replaced)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskColorsUiState.Loading)

    fun onAction(action: TaskColorsAction) {
        val before = latest.value ?: (uiState.value as? TaskColorsUiState.Ready)?.colors ?: return
        when (action) {
            is TaskColorsAction.Change -> {
                val after = action.change(before)
                if (before.palette != Palette.OWN && before.own != null && after.own != before.own) replaced.value = before
                set(after)
            }
            TaskColorsAction.Undo -> {
                replaced.value?.let(::set)
                replaced.value = null
            }
            TaskColorsAction.UndoExpired -> replaced.value = null
        }
    }

    private fun set(colors: TaskColors) {
        latest.value = colors
        if (saving?.isActive == true) return // Der laufende Durchgang nimmt den neuen Stand noch mit.
        // Auch wer sofort zurückgeht, verliert die letzte Änderung nicht.
        saving = viewModelScope.launch(NonCancellable) {
            do {
                val now = latest.value ?: break
                settings.change { it.copy(taskColors = now) }
            } while (latest.value != now)
        }
    }
}
