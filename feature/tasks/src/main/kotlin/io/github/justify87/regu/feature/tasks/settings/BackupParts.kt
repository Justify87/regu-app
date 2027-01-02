package io.github.justify87.regu.feature.tasks.settings

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.feature.tasks.R
import java.time.LocalDate

internal class BackupFiles(val create: () -> Unit, val restore: () -> Unit)

/** Wohin gesichert und woher gelesen wird, bestimmt die Dateiauswahl von Android. */
@Composable
internal fun rememberBackupFiles(today: LocalDate, onAction: (SettingsAction) -> Unit): BackupFiles {
    val create = rememberLauncherForActivityResult(CreateDocument("application/json")) { file ->
        if (file != null) onAction(SettingsAction.Export(file.toString()))
    }
    // Alle Dateiarten: Manche Speicherorte kennen JSON nicht. Der Inhalt wird beim Lesen geprüft.
    val pick = rememberLauncherForActivityResult(OpenDocument()) { file ->
        if (file != null) onAction(SettingsAction.ReadBackup(file.toString()))
    }
    return BackupFiles(
        create = { create.launchIfPossible("regu-$today.json") },
        restore = { pick.launchIfPossible(arrayOf("*/*")) },
    )
}

/** Auf seltenen Geräten fehlt die Dateiauswahl. Dann passiert nichts, statt dass die App abstürzt. */
internal fun <T> ActivityResultLauncher<T>.launchIfPossible(input: T) = try {
    launch(input)
} catch (_: ActivityNotFoundException) {
    Unit
}

@Composable
internal fun ImportDialog(content: BackupContent.Tasks, inApp: Int, onAction: (SettingsAction) -> Unit) {
    val inFile = content.tasks.size
    AlertDialog(
        onDismissRequest = { onAction(SettingsAction.CancelImport) },
        title = { Text(stringResource(R.string.tasks_backup_restore)) },
        text = {
            Text(
                pluralStringResource(R.plurals.tasks_import_in_file, inFile, inFile) + " " +
                    pluralStringResource(R.plurals.tasks_import_in_app, inApp, inApp) + "\n\n" +
                    stringResource(if (content.settings == null) R.string.tasks_import_explain else R.string.tasks_import_explain_settings),
            )
        },
        confirmButton = {
            TextButton(onClick = { onAction(SettingsAction.Import(replace = false)) }) {
                Text(stringResource(R.string.tasks_import_add))
            }
            TextButton(onClick = { onAction(SettingsAction.Import(replace = true)) }) {
                Text(stringResource(R.string.tasks_import_replace))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(SettingsAction.CancelImport) }) {
                Text(stringResource(R.string.tasks_cancel))
            }
        },
    )
}

@Composable
internal fun BackupNoticeEffect(notice: BackupNotice?, host: SnackbarHostState, onShown: () -> Unit) {
    if (notice == null) return
    val message = when (notice) {
        is BackupNotice.Exported ->
            pluralStringResource(R.plurals.tasks_backup_exported, notice.count, notice.count)
        is BackupNotice.Imported ->
            pluralStringResource(R.plurals.tasks_backup_imported, notice.count, notice.count)
        BackupNotice.ExportFailed -> stringResource(R.string.tasks_backup_export_failed)
        BackupNotice.Unreadable -> stringResource(R.string.tasks_backup_unreadable)
        BackupNotice.TooNew -> stringResource(R.string.tasks_backup_too_new)
        BackupNotice.NoTasks -> stringResource(R.string.tasks_backup_no_tasks)
        BackupNotice.FolderRefused -> stringResource(R.string.tasks_auto_backup_refused)
    }
    LaunchedEffect(notice) {
        host.showSnackbar(message)
        onShown()
    }
}
