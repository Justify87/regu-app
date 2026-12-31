package io.github.justify87.regu.feature.tasks.list

import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import io.github.justify87.regu.feature.tasks.Choice
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.UndoSnackbarHost
import io.github.justify87.regu.core.designsystem.R as DesignR

@Composable
internal fun TaskListRoute(
    onEditTask: (Long?) -> Unit,
    viewModel: TaskListViewModel = metroViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReportDrawnWhen { state is TaskListUiState.Ready } // Android misst den Start bis hier.
    val editTask = (state as? TaskListUiState.Ready)?.editTask
    LaunchedEffect(editTask) {
        if (editTask != null) {
            viewModel.onAction(TaskListAction.EditOpened)
            onEditTask(editTask)
        }
    }
    TaskListScreen(state, viewModel::onAction, onEditTask)
}

@Composable
internal fun TaskListScreen(
    state: TaskListUiState,
    onAction: (TaskListAction) -> Unit,
    onEditTask: (Long?) -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { if (state is TaskListUiState.Ready) TopArea(state, onAction) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onEditTask(null) }, shape = CircleShape, modifier = Modifier.size(80.dp)) {
                Icon(
                    painter = painterResource(DesignR.drawable.ic_add),
                    contentDescription = stringResource(R.string.tasks_new),
                    modifier = Modifier.size(32.dp),
                )
            }
        },
        snackbarHost = {
            val host = remember { SnackbarHostState() }
            val ready = state as? TaskListUiState.Ready
            BackupNoticeEffect(ready?.notice, host, onShown = { onAction(TaskListAction.NoticeShown) })
            UndoSnackbarHost(
                undoable = ready?.undoable,
                onUndo = { onAction(TaskListAction.Undo(it)) },
                onExpired = { onAction(TaskListAction.UndoExpired(it)) },
                host = host,
            )
        },
    ) { insets ->
        if (state is TaskListUiState.Ready) {
            TaskList(state, onAction, onEditTask, insets)
            if (state.pendingImport != null) ImportDialog(state.pendingImport.size, state.total, onAction)
        }
    }
}

@Composable
private fun TaskList(
    state: TaskListUiState.Ready,
    onAction: (TaskListAction) -> Unit,
    onEditTask: (Long) -> Unit,
    insets: PaddingValues,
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
        modifier = Modifier
            .padding(top = insets.calculateTopPadding())
            .consumeWindowInsets(insets)
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = 16.dp),
        // Die Karten laufen bis zum unteren Rand durch. Am Ende bleibt Platz für den Plus-Knopf.
        contentPadding = PaddingValues(bottom = insets.calculateBottomPadding() + 112.dp),
        verticalArrangement = Arrangement.spacedBy(SegmentGap),
    ) {
        itemsIndexed(state.tasks, key = { _, item -> item.task.id }, contentType = { _, _ -> "task" }) { index, item ->
            TaskCard(
                item = item,
                shape = segmentShape(index, state.tasks.size),
                onToggle = {
                    val done = item.urgency.elapsedDays == 0L
                    onAction(if (done) TaskListAction.Uncomplete(item.task) else TaskListAction.Complete(item.task))
                },
                onOpen = { onEditTask(item.task.id) },
                modifier = Modifier.animateItem(placementSpec = glide),
            )
        }
    }
}

/** Bleibt beim Scrollen stehen, damit der aktive Filter immer zu sehen ist. */
@Composable
private fun TopArea(state: TaskListUiState.Ready, onAction: (TaskListAction) -> Unit) {
    Column(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
    ) {
        Header(state, onAction)
        if (state.categories.isNotEmpty()) Filter(state, onAction)
    }
}

@Composable
private fun Header(state: TaskListUiState.Ready, onAction: (TaskListAction) -> Unit) {
    Row(
        modifier = Modifier.heightIn(min = 60.dp).padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Titles(state, Modifier.weight(1f))
        BackupMenu(state.today, canExport = state.total > 0, onAction)
    }
}

/** Titel und Status in einer Zeile. Passt das nicht, etwa bei großer Schrift, rutscht der Status darunter. */
@Composable
private fun Titles(state: TaskListUiState.Ready, modifier: Modifier) {
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.tasks_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.alignByBaseline(),
        )
        Text(
            text = when {
                state.total == 0 -> stringResource(R.string.tasks_empty)
                state.overdue > 0 -> pluralStringResource(R.plurals.tasks_status_overdue, state.overdue, state.overdue)
                state.dueToday > 0 ->
                    pluralStringResource(R.plurals.tasks_status_today, state.dueToday, state.dueToday)
                else -> stringResource(R.string.tasks_status_fine)
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alignByBaseline(),
        )
    }
}

@Composable
private fun Filter(state: TaskListUiState.Ready, onAction: (TaskListAction) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Choice(stringResource(R.string.tasks_filter_all), selected = state.category == null) {
            onAction(TaskListAction.Filter(null))
        }
        state.categories.forEach { name ->
            val selected = name == state.category
            Choice(name, selected) { onAction(TaskListAction.Filter(if (selected) null else name)) }
        }
    }
}
