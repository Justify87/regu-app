package io.github.justify87.regu.feature.tasks.pause

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.openPause
import io.github.justify87.regu.core.domain.withPause
import java.time.LocalDate
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PauseUiState {
    data object Loading : PauseUiState

    /** [pause] ist die laufende oder geplante. */
    data class Ready(val today: LocalDate, val pause: Pause?) : PauseUiState
}

sealed interface PauseAction {
    /** Ohne [pause] endet die laufende, eine geplante ist abgesagt. */
    data class Set(val pause: Pause?) : PauseAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class PauseViewModel(today: Today, private val settings: Settings) : ViewModel() {
    val uiState: StateFlow<PauseUiState> =
        combine(today.observe(), settings.current) { day, settings -> PauseUiState.Ready(day, settings.openPause(day)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PauseUiState.Loading)

    fun onAction(action: PauseAction) {
        val today = (uiState.value as? PauseUiState.Ready)?.today ?: return
        when (action) {
            // Die Seite schließt sich gleich danach, gespeichert wird trotzdem.
            is PauseAction.Set -> viewModelScope.launch(NonCancellable) { settings.change { it.withPause(action.pause, today) } }
        }
    }
}
