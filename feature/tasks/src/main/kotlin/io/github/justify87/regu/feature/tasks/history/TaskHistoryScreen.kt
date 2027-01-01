package io.github.justify87.regu.feature.tasks.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.justify87.regu.core.designsystem.SegmentGap
import io.github.justify87.regu.core.designsystem.segmentShape
import io.github.justify87.regu.feature.tasks.BackButton
import io.github.justify87.regu.feature.tasks.Calendar
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.UndoSnackbarHost
import io.github.justify87.regu.feature.tasks.asText
import io.github.justify87.regu.core.designsystem.R as DesignR
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
internal fun TaskHistoryRoute(
    taskId: Long,
    onBack: () -> Unit,
    viewModel: TaskHistoryViewModel =
        assistedMetroViewModel<TaskHistoryViewModel, TaskHistoryViewModel.Factory> { create(taskId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val gone = state is TaskHistoryUiState.Gone
    LaunchedEffect(gone) { if (gone) onBack() }
    TaskHistoryScreen(state, viewModel::onAction, onBack)
}

@Composable
internal fun TaskHistoryScreen(
    state: TaskHistoryUiState,
    onAction: (TaskHistoryAction) -> Unit,
    onBack: () -> Unit,
) {
    val ready = state as? TaskHistoryUiState.Ready
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopArea(ready?.title.orEmpty(), onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(stringResource(R.string.tasks_backfill)) },
                // Den sichtbaren Text gibt dieser Knopf nicht an Vorlesehilfen weiter, darum steht er hier noch einmal.
                icon = { Icon(painterResource(DesignR.drawable.ic_add), stringResource(R.string.tasks_backfill)) },
                onClick = { showCalendar = true },
            )
        },
        snackbarHost = {
            if (ready == null) return@Scaffold
            UndoSnackbarHost(
                lastStep = ready.lastStep,
                onUndo = { onAction(TaskHistoryAction.Undo(it)) },
                onExpired = { onAction(TaskHistoryAction.UndoExpired(it)) },
                today = ready.today,
            )
        },
    ) { insets ->
        if (ready == null) return@Scaffold
        LazyColumn(
            modifier = Modifier.padding(insets).fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 88.dp), // Platz für den Knopf
            verticalArrangement = Arrangement.spacedBy(SegmentGap),
        ) {
            if (ready.history.isEmpty()) {
                item { Text(stringResource(R.string.tasks_history_empty), style = MaterialTheme.typography.bodyLarge) }
            }
            itemsIndexed(ready.history, key = { _, day -> day.toEpochDay() }) { index, day ->
                HistoryRow(
                    day = day,
                    previous = ready.history.getOrNull(index + 1),
                    shape = segmentShape(index, ready.history.size),
                    modifier = Modifier.animateItem(),
                )
            }
        }
        if (showCalendar) {
            Calendar(
                selected = null,
                latest = ready.today,
                taken = ready.history.toSet(),
                onPick = {
                    onAction(TaskHistoryAction.Backfill(it))
                    showCalendar = false
                },
                onClose = { showCalendar = false },
            )
        }
    }
}

@Composable
private fun TopArea(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .heightIn(min = 60.dp)
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BackButton(onBack)
        Column {
            Text(stringResource(R.string.tasks_history_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HistoryRow(day: LocalDate, previous: LocalDate?, shape: Shape, modifier: Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(day.asText(), style = MaterialTheme.typography.bodyLarge)
            if (previous != null) {
                val gap = ChronoUnit.DAYS.between(previous, day).toInt()
                Text(
                    text = pluralStringResource(R.plurals.tasks_history_gap, gap, gap),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
