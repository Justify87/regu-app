package io.github.justify87.regu.feature.tasks.settings

import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.domain.AutoBackupState
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.ChoiceSheet
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.dayText
import io.github.justify87.regu.core.designsystem.R as DesignR
import java.time.LocalDate

/** Hier beginnt die Auswahl. Ganz oben im Speicher erlaubt Android keinen Ordner, das sähe nach einem Fehler aus. */
private val Documents = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Documents")

@Composable
internal fun AutoBackupState.text(today: LocalDate): String {
    val last = last
    return when {
        folder == null -> stringResource(R.string.tasks_auto_backup_off)
        failed -> stringResource(R.string.tasks_auto_backup_failed)
        last == null -> stringResource(R.string.tasks_auto_backup_on)
        else -> stringResource(R.string.tasks_auto_backup_last, dayText(last, today))
    }
}

/** Der Ordner kommt aus der Auswahl von Android, Regu darf dann nur dort hinein. */
@Composable
internal fun AutoBackupSheet(state: AutoBackupState, onAction: (SettingsAction) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_auto_backup), onClosed) { close ->
        val pick = rememberLauncherForActivityResult(OpenDocumentTree()) { folder ->
            if (folder != null) {
                onAction(SettingsAction.BackUpTo(folder.toString()))
                close()
            }
        }
        Text(
            text = stringResource(if (state.failed) R.string.tasks_auto_backup_problem else R.string.tasks_auto_backup_explain),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        ChoiceRow(
            text = stringResource(R.string.tasks_auto_backup_pick),
            selected = false,
            icon = DesignR.drawable.ic_next,
            below = state.folder?.ifEmpty { null },
            onClick = { pick.launchIfPossible(Documents) },
        )
        if (state.folder != null) {
            ChoiceRow(stringResource(R.string.tasks_auto_backup_stop), selected = false, onClick = {
                onAction(SettingsAction.StopAutoBackup)
                close()
            })
        }
    }
