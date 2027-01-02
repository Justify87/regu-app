package io.github.justify87.regu.feature.tasks.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.AutoBackupState
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.SampleSet
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.TestMode
import io.github.justify87.regu.core.domain.TestModeState
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.core.domain.categories
import io.github.justify87.regu.feature.tasks.TaskUndo
import java.time.LocalDate
import java.time.Period
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface SettingsUiState {
    data object Loading : SettingsUiState

    data class Ready(
        val today: LocalDate,
        val settings: UserSettings,
        val taskCount: Int,
        val categories: List<String>,
        val pendingImport: BackupContent.Tasks? = null,
        val notice: BackupNotice? = null,
        val auto: AutoBackupState = AutoBackupState(),
        val testMode: TestModeState = TestModeState(),
    ) : SettingsUiState
}

/** Ergebnis einer Sicherung, einmal kurz eingeblendet. */
sealed interface BackupNotice {
    data class Exported(val count: Int) : BackupNotice

    data class Imported(val count: Int) : BackupNotice

    data object ExportFailed : BackupNotice

    data object Unreadable : BackupNotice

    data object TooNew : BackupNotice

    data object NoTasks : BackupNotice

    data object FolderRefused : BackupNotice
}

sealed interface SettingsAction {
    data class Change(val change: (UserSettings) -> UserSettings) : SettingsAction

    data class Export(val file: String) : SettingsAction

    data class ReadBackup(val file: String) : SettingsAction

    data class Import(val replace: Boolean) : SettingsAction

    data object CancelImport : SettingsAction

    data object NoticeShown : SettingsAction

    data class BackUpTo(val folder: String) : SettingsAction

    data object StopAutoBackup : SettingsAction

    data class UseTestMode(val on: Boolean) : SettingsAction

    data class Skip(val step: Period) : SettingsAction

    data object BackToRealDay : SettingsAction

    data class Refill(val set: SampleSet) : SettingsAction
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SettingsViewModel(
    private val repository: TaskRepository,
    today: Today,
    private val settings: Settings,
    private val undo: TaskUndo,
    private val backup: Backup,
    private val autoBackup: AutoBackup,
    private val testMode: TestMode,
) : ViewModel() {
    private data class Local(val pendingImport: BackupContent.Tasks? = null, val notice: BackupNotice? = null)

    private val local = MutableStateFlow(Local())

    val uiState: StateFlow<SettingsUiState> =
        combine(repository.tasks, today.observe(), settings.current, local, autoBackup.state) { tasks, day, settings, local, auto ->
            SettingsUiState.Ready(day, settings, tasks.size, tasks.categories(), local.pendingImport, local.notice, auto)
        }.combine(testMode.state) { ready, test -> ready.copy(testMode = test) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState.Loading)

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.Change -> viewModelScope.launch { settings.change(action.change) }
            is SettingsAction.Export -> viewModelScope.launch { export(action.file) }
            is SettingsAction.ReadBackup -> viewModelScope.launch { readBackup(action.file) }
            is SettingsAction.Import -> confirmImport(action.replace)
            SettingsAction.CancelImport -> local.update { it.copy(pendingImport = null) }
            SettingsAction.NoticeShown -> notify(null)
            is SettingsAction.BackUpTo -> viewModelScope.launch {
                if (!autoBackup.use(action.folder)) notify(BackupNotice.FolderRefused)
            }
            SettingsAction.StopAutoBackup -> viewModelScope.launch { autoBackup.stop() }
            is SettingsAction.UseTestMode -> viewModelScope.launch { switch { if (action.on) testMode.turnOn() else testMode.turnOff() } }
            is SettingsAction.Skip -> viewModelScope.launch { testMode.skip(action.step) }
            SettingsAction.BackToRealDay -> viewModelScope.launch { switch { testMode.backToRealDay() } }
            is SettingsAction.Refill -> viewModelScope.launch { switch { testMode.refill(action.set) } }
        }
    }

    /** Das offene Rückgängig passt danach nicht mehr. Schließt sich die Seite, geht es trotzdem zu Ende. */
    private suspend fun switch(change: suspend () -> Unit) = withContext(NonCancellable) {
        change()
        undo.clear()
    }

    private fun notify(notice: BackupNotice?) = local.update { it.copy(notice = notice) }

    private suspend fun export(file: String) {
        val count = backup.export(file)
        notify(if (count == null) BackupNotice.ExportFailed else BackupNotice.Exported(count))
    }

    private suspend fun readBackup(file: String) {
        when (val content = backup.read(file)) {
            BackupContent.Unreadable -> notify(BackupNotice.Unreadable)
            BackupContent.TooNew -> notify(BackupNotice.TooNew)
            is BackupContent.Tasks -> when {
                content.tasks.isEmpty() -> notify(BackupNotice.NoTasks)
                // In der leeren App machen Ersetzen und Hinzufügen keinen Unterschied.
                repository.tasks.first().isEmpty() -> import(content, replace = false)
                else -> local.update { it.copy(pendingImport = content) }
            }
        }
    }

    private fun confirmImport(replace: Boolean) {
        val content = local.value.pendingImport ?: return
        local.update { it.copy(pendingImport = null) } // Doppeltes Antippen importiert nur einmal.
        viewModelScope.launch { import(content, replace) }
    }

    private suspend fun import(content: BackupContent.Tasks, replace: Boolean) {
        backup.import(content, replace)
        undo.clear()
        notify(BackupNotice.Imported(content.tasks.size))
    }
}
