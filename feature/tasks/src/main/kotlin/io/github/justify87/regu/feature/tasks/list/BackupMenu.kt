package io.github.justify87.regu.feature.tasks.list

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.RoundButton
import java.time.LocalDate
import io.github.justify87.regu.core.designsystem.R as DesignR

/** Sicherung erstellen und einspielen. Wohin und woher, bestimmt die Dateiauswahl von Android. */
@Composable
internal fun BackupMenu(today: LocalDate, canExport: Boolean, onAction: (TaskListAction) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val create = rememberLauncherForActivityResult(CreateDocument("application/json")) { file ->
        if (file != null) onAction(TaskListAction.Export(file.toString()))
    }
    // Alle Dateiarten: Manche Speicherorte kennen JSON nicht. Der Inhalt wird beim Lesen geprüft.
    val pick = rememberLauncherForActivityResult(OpenDocument()) { file ->
        if (file != null) onAction(TaskListAction.ReadBackup(file.toString()))
    }
    Box {
        RoundButton(DesignR.drawable.ic_more, stringResource(R.string.tasks_more), onClick = { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tasks_backup_create)) },
                enabled = canExport,
                onClick = {
                    open = false
                    create.launchIfPossible("regu-$today.json")
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tasks_backup_restore)) },
                onClick = {
                    open = false
                    pick.launchIfPossible(arrayOf("*/*"))
                },
            )
        }
    }
}

/** Auf seltenen Geräten fehlt die Dateiauswahl. Dann passiert nichts, statt dass die App abstürzt. */
private fun <T> ActivityResultLauncher<T>.launchIfPossible(input: T) = try {
    launch(input)
} catch (_: ActivityNotFoundException) {
    Unit
}

@Composable
internal fun ImportDialog(inFile: Int, inApp: Int, onAction: (TaskListAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(TaskListAction.CancelImport) },
        title = { Text(stringResource(R.string.tasks_backup_restore)) },
        text = {
            Text(
                pluralStringResource(R.plurals.tasks_import_in_file, inFile, inFile) + " " +
                    pluralStringResource(R.plurals.tasks_import_in_app, inApp, inApp) + "\n\n" +
                    stringResource(R.string.tasks_import_explain),
            )
        },
        confirmButton = {
            TextButton(onClick = { onAction(TaskListAction.Import(replace = false)) }) {
                Text(stringResource(R.string.tasks_import_add))
            }
            TextButton(onClick = { onAction(TaskListAction.Import(replace = true)) }) {
                Text(stringResource(R.string.tasks_import_replace))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(TaskListAction.CancelImport) }) {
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
    }
    LaunchedEffect(notice) {
        host.showSnackbar(message)
        onShown()
    }
}
