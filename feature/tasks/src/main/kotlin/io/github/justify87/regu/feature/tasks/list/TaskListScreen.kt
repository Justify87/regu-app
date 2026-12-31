package io.github.justify87.regu.feature.tasks.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.core.designsystem.SegmentGap
import io.github.justify87.regu.core.designsystem.segmentShape
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.UndoSnackbarHost
import io.github.justify87.regu.core.designsystem.R as DesignR

@Composable
internal fun TaskListRoute(
    onAddTask: () -> Unit,
    onOpenTask: (Long) -> Unit,
    viewModel: TaskListViewModel = metroViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TaskListScreen(state, viewModel::onAction, onAddTask, onOpenTask)
}

@Composable
internal fun TaskListScreen(
    state: TaskListUiState,
    onAction: (TaskListAction) -> Unit,
    onAddTask: () -> Unit,
    onOpenTask: (Long) -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTask, shape = CircleShape, modifier = Modifier.size(80.dp)) {
                Icon(
                    painter = painterResource(DesignR.drawable.ic_add),
                    contentDescription = stringResource(R.string.tasks_new),
                    modifier = Modifier.size(32.dp),
                )
            }
        },
        snackbarHost = {
            UndoSnackbarHost(
                undoable = (state as? TaskListUiState.Ready)?.undoable,
                onUndo = { onAction(TaskListAction.Undo(it)) },
                onExpired = { onAction(TaskListAction.UndoExpired(it)) },
            )
        },
    ) { insets ->
        if (state is TaskListUiState.Ready) TaskList(state, onAction, onOpenTask, Modifier.padding(insets))
    }
}

@Composable
private fun TaskList(
    state: TaskListUiState.Ready,
    onAction: (TaskListAction) -> Unit,
    onOpenTask: (Long) -> Unit,
    modifier: Modifier,
) {
    val listState = rememberLazyListState()
    val glide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    // Sonst läuft die Liste einer Karte hinterher, die beim Abhaken nach unten wandert.
    // Nur bei neuer Reihenfolge, damit nichts ein laufendes Scrollen abbricht.
    val order = state.tasks.map { it.task.id }
    val shown = remember { arrayOf(order) }
    SideEffect {
        if (shown[0] != order) {
            shown[0] = order
            listState.requestScrollToItem(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
        }
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 112.dp), // Platz für den Plus-Knopf
        verticalArrangement = Arrangement.spacedBy(SegmentGap),
    ) {
        item(key = "title") { Header(state) }
        itemsIndexed(state.tasks, key = { _, item -> item.task.id }) { index, item ->
            TaskCard(
                item = item,
                shape = segmentShape(index, state.tasks.size),
                onDone = { onAction(TaskListAction.Complete(item.task)) },
                onOpen = { onOpenTask(item.task.id) },
                modifier = Modifier.animateItem(placementSpec = glide),
            )
        }
    }
}

@Composable
private fun Header(state: TaskListUiState.Ready) {
    Column(
        modifier = Modifier.padding(start = 4.dp, top = 40.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(stringResource(R.string.tasks_title), style = MaterialTheme.typography.displayMedium)
        Text(
            text = when {
                state.tasks.isEmpty() -> stringResource(R.string.tasks_empty)
                state.overdue > 0 -> pluralStringResource(R.plurals.tasks_status_overdue, state.overdue, state.overdue)
                state.dueToday > 0 ->
                    pluralStringResource(R.plurals.tasks_status_today, state.dueToday, state.dueToday)
                else -> stringResource(R.string.tasks_status_fine)
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
