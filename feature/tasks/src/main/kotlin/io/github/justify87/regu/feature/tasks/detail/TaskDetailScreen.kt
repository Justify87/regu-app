package io.github.justify87.regu.feature.tasks.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.justify87.regu.core.designsystem.SegmentGap
import io.github.justify87.regu.core.designsystem.segmentShape
import io.github.justify87.regu.core.designsystem.urgencyColors
import io.github.justify87.regu.core.domain.RankedTask
import io.github.justify87.regu.feature.tasks.BackButton
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.UndoSnackbarHost
import io.github.justify87.regu.feature.tasks.asText
import io.github.justify87.regu.feature.tasks.dueText
import io.github.justify87.regu.feature.tasks.intervalText
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
internal fun TaskDetailRoute(
    taskId: Long,
    onBack: () -> Unit,
    viewModel: TaskDetailViewModel =
        assistedMetroViewModel<TaskDetailViewModel, TaskDetailViewModel.Factory> { create(taskId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TaskDetailScreen(state, viewModel::onAction, onBack)
}

@Composable
internal fun TaskDetailScreen(
    state: TaskDetailUiState,
    onAction: (TaskDetailAction) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            UndoSnackbarHost(
                undoable = (state as? TaskDetailUiState.Ready)?.undoable,
                onUndo = { onAction(TaskDetailAction.Undo(it)) },
                onExpired = { onAction(TaskDetailAction.UndoExpired(it)) },
            )
        },
    ) { insets ->
        LazyColumn(
            modifier = Modifier.padding(insets).fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(SegmentGap),
        ) {
            item(key = "back") { BackButton(onBack) }
            if (state is TaskDetailUiState.Ready) {
                item(key = "summary") {
                    Summary(state.item, onDone = { onAction(TaskDetailAction.Complete(state.item.task)) })
                }
                item(key = "history") {
                    Text(
                        text = stringResource(R.string.tasks_history_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = 4.dp, top = 28.dp, bottom = 12.dp),
                    )
                }
                itemsIndexed(state.history, key = { _, day -> day.toEpochDay() }) { index, day ->
                    HistoryRow(day, previous = state.history.getOrNull(index + 1), index, state.history.size)
                }
            }
        }
    }
}

@Composable
private fun Summary(item: RankedTask, onDone: () -> Unit) {
    val colors = urgencyColors(item.urgency.heat)
    val doneToday = item.urgency.elapsedDays == 0L
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 13.dp),
        shape = RoundedCornerShape(36.dp),
        color = colors.container,
        contentColor = colors.content,
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.task.title, style = MaterialTheme.typography.displaySmall)
            Text(
                text = dueText(item.urgency),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(intervalText(item.task.intervalDays), style = MaterialTheme.typography.bodyLarge)
            Button(
                onClick = onDone,
                enabled = !doneToday,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.content,
                    contentColor = colors.container,
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp).heightIn(min = 64.dp),
            ) {
                Text(
                    text = stringResource(if (doneToday) R.string.tasks_done_today else R.string.tasks_done),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

@Composable
private fun HistoryRow(day: LocalDate, previous: LocalDate?, index: Int, count: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = segmentShape(index, count),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(day.asText(), style = MaterialTheme.typography.titleMedium)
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
