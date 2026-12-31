package io.github.justify87.regu.feature.tasks.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.feature.tasks.R

@Composable
internal fun TaskListRoute(viewModel: TaskListViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TaskListScreen(state = state, onAction = viewModel::onAction)
}

/** Bewusst schlicht, nur bedienbar. Das Design kommt in M03. */
@Composable
internal fun TaskListScreen(state: TaskListUiState, onAction: (TaskListAction) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.safeDrawingPadding()) {
            TaskList(state, onAction)
            if (state is TaskListUiState.Ready) {
                UndoSnackbar(state.undoable, onAction, Modifier.align(Alignment.BottomCenter))
                state.history?.let { HistoryDialog(it, onClose = { onAction(TaskListAction.HideHistory) }) }
            }
        }
    }
}

/** Überschrift und Formular scrollen mit, damit auch bei offener Tastatur alles erreichbar ist. */
@Composable
private fun TaskList(state: TaskListUiState, onAction: (TaskListAction) -> Unit) {
    val listState = rememberLazyListState()
    // Sonst läuft die Liste einer Karte hinterher, die beim Abhaken nach unten wandert.
    SideEffect {
        listState.requestScrollToItem(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 88.dp), // Platz für die Meldung mit "Rückgängig"
    ) {
        item(key = "title") {
            Text(stringResource(R.string.tasks_title), style = MaterialTheme.typography.displaySmall)
        }
        item(key = "form") { AddTaskForm(onAdd = onAction) }
        if (state is TaskListUiState.Ready) {
            if (state.tasks.isEmpty()) item(key = "empty") { Text(stringResource(R.string.tasks_empty)) }
            items(state.tasks, key = { it.task.id }) { item ->
                TaskCard(
                    item = item,
                    onDone = { onAction(TaskListAction.Complete(item.task)) },
                    onShowHistory = { onAction(TaskListAction.ShowHistory(item.task)) },
                )
            }
        }
    }
}

@Composable
private fun UndoSnackbar(
    undoable: UndoableCompletion?,
    onAction: (TaskListAction) -> Unit,
    modifier: Modifier,
) {
    val host = remember { SnackbarHostState() }
    if (undoable != null) {
        val message = stringResource(R.string.tasks_done_message, undoable.title)
        val undo = stringResource(R.string.tasks_undo)
        LaunchedEffect(undoable) {
            val result = host.showSnackbar(message, undo, duration = SnackbarDuration.Long)
            onAction(
                if (result == SnackbarResult.ActionPerformed) TaskListAction.Undo(undoable)
                else TaskListAction.UndoExpired(undoable),
            )
        }
    }
    SnackbarHost(host, modifier)
}
