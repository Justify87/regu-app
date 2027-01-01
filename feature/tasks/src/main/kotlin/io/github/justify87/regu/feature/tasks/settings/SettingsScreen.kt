package io.github.justify87.regu.feature.tasks.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.core.designsystem.SegmentGap
import io.github.justify87.regu.core.designsystem.segmentShape
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.feature.tasks.BackButton
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.RoundButton
import io.github.justify87.regu.core.designsystem.R as DesignR

@Composable
internal fun SettingsRoute(onBack: () -> Unit, viewModel: SettingsViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(state, viewModel::onAction, onBack)
}

@Composable
internal fun SettingsScreen(state: SettingsUiState, onAction: (SettingsAction) -> Unit, onBack: () -> Unit) {
    val ready = state as? SettingsUiState.Ready
    val host = remember { SnackbarHostState() }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopArea(onBack) },
        snackbarHost = { SnackbarHost(host) },
    ) { insets ->
        if (ready == null) return@Scaffold
        BackupNoticeEffect(ready.notice, host, onShown = { onAction(SettingsAction.NoticeShown) })
        Column(
            modifier = Modifier
                .padding(insets)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(SegmentGap),
        ) {
            SectionTitle(stringResource(R.string.tasks_settings_days_title))
            DaysAhead(ready.daysAhead, onChange = { onAction(SettingsAction.ShowDaysAhead(it)) })
            SectionTitle(stringResource(R.string.tasks_settings_backup_title))
            val backup = rememberBackupFiles(ready.today, onAction)
            SettingsRow(
                title = stringResource(R.string.tasks_backup_create),
                shape = segmentShape(0, 2),
                enabled = ready.taskCount > 0,
                onClick = backup.create,
            )
            SettingsRow(stringResource(R.string.tasks_backup_restore), segmentShape(1, 2), onClick = backup.restore)
        }
        if (ready.pendingImport != null) ImportDialog(ready.pendingImport.size, ready.taskCount, onAction)
    }
}

@Composable
private fun TopArea(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BackButton(onBack)
        Text(stringResource(R.string.tasks_settings), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 6.dp).semantics { heading() },
    )
}

@Composable
private fun DaysAhead(days: Int, onChange: (Int) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = segmentShape(0, 1),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 64.dp).padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(stringResource(R.string.tasks_settings_days), style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = stringResource(R.string.tasks_settings_days_explain),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            RoundButton(
                icon = DesignR.drawable.ic_remove,
                description = stringResource(R.string.tasks_settings_days_less),
                onClick = { onChange(days - 1) },
                enabled = days > Settings.DAYS_AHEAD.first,
            )
            Text(
                text = days.toString(),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 44.dp),
            )
            RoundButton(
                icon = DesignR.drawable.ic_add,
                description = stringResource(R.string.tasks_settings_days_more),
                onClick = { onChange(days + 1) },
                enabled = days < Settings.DAYS_AHEAD.last,
            )
        }
    }
}

@Composable
private fun SettingsRow(title: String, shape: Shape, enabled: Boolean = true, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .alpha(if (enabled) 1f else 0.4f),
        )
    }
}
