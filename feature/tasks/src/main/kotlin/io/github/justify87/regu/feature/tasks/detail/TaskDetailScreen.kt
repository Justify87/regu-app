package io.github.justify87.regu.feature.tasks.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.justify87.regu.core.designsystem.SegmentGap
import io.github.justify87.regu.core.designsystem.segmentShape
import io.github.justify87.regu.core.designsystem.SharedCard
import io.github.justify87.regu.core.designsystem.urgencyColors
import io.github.justify87.regu.core.domain.RankedTask
import io.github.justify87.regu.feature.tasks.BackButton
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.RoundButton
import io.github.justify87.regu.feature.tasks.UndoSnackbarHost
import io.github.justify87.regu.feature.tasks.asText
import io.github.justify87.regu.feature.tasks.dueText
import io.github.justify87.regu.feature.tasks.intervalText
import io.github.justify87.regu.feature.tasks.sharedKey
import io.github.justify87.regu.core.designsystem.R as DesignR
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
internal fun TaskDetailRoute(
    taskId: Long,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    viewModel: TaskDetailViewModel =
        assistedMetroViewModel<TaskDetailViewModel, TaskDetailViewModel.Factory> { create(taskId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val leave = state is TaskDetailUiState.Gone || (state as? TaskDetailUiState.Ready)?.deleted == true
    LaunchedEffect(leave) { if (leave) onBack() }
    TaskDetailScreen(state, viewModel::onAction, onEdit, onBack)
}

@Composable
internal fun TaskDetailScreen(
    state: TaskDetailUiState,
    onAction: (TaskDetailAction) -> Unit,
    onEdit: () -> Unit,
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
            item(key = "back") {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackButton(onBack)
                    Spacer(Modifier.weight(1f))
                    if (state is TaskDetailUiState.Ready) {
                        RoundButton(DesignR.drawable.ic_edit, stringResource(R.string.tasks_edit), onEdit)
                        RoundButton(
                            icon = DesignR.drawable.ic_delete,
                            description = stringResource(R.string.tasks_delete),
                            onClick = { onAction(TaskDetailAction.Delete(state.item.task)) },
                        )
                    }
                }
            }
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
                    HistoryRow(
                        day = day,
                        previous = state.history.getOrNull(index + 1),
                        shape = segmentShape(index, state.history.size),
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

private val SummaryShape = RoundedCornerShape(36.dp)

@Composable
private fun Summary(item: RankedTask, onDone: () -> Unit) {
    val colors = urgencyColors(item.urgency.heat)
    val doneToday = item.urgency.elapsedDays == 0L
    val haptics = LocalHapticFeedback.current
    SharedCard(
        key = sharedKey(item.task.id),
        shape = SummaryShape,
        colors = colors,
        modifier = Modifier.padding(top = 13.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.task.title, style = MaterialTheme.typography.displaySmall)
            Text(
                text = dueText(item.urgency),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = listOfNotNull(intervalText(item.task.intervalDays), item.task.category).joinToString(" · "),
                style = MaterialTheme.typography.bodyLarge,
            )
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    onDone()
                },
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
private fun HistoryRow(day: LocalDate, previous: LocalDate?, shape: Shape, modifier: Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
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
