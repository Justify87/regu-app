package io.github.justify87.regu.feature.tasks.list

import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.designsystem.RegisterTabs
import io.github.justify87.regu.core.designsystem.SegmentGap
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Mark
import io.github.justify87.regu.core.domain.PlannedTask
import io.github.justify87.regu.feature.tasks.Choice
import io.github.justify87.regu.feature.tasks.LastStep
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.UndoSnackbarHost
import io.github.justify87.regu.feature.tasks.colors.TaskPaint
import io.github.justify87.regu.feature.tasks.colors.rememberTaskPaint
import io.github.justify87.regu.feature.tasks.icons.CategoryDisc
import io.github.justify87.regu.feature.tasks.tabText
import java.time.LocalDate
import kotlinx.coroutines.launch
import io.github.justify87.regu.core.designsystem.R as DesignR

/** [onNewTask] bekommt den Tag der offenen Registerkarte. */
internal class TaskListLinks(
    val onNewTask: (LocalDate) -> Unit,
    val onEditTask: (Long) -> Unit,
    val onSettings: () -> Unit,
    val onPause: () -> Unit,
    val onTestMode: () -> Unit,
)

@Composable
internal fun TaskListRoute(links: TaskListLinks, viewModel: TaskListViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReportDrawnWhen { state is TaskListUiState.Ready } // Android misst den Start bis hier.
    (state as? TaskListUiState.Ready)?.let { TaskListScreen(it, viewModel::onAction, links) }
}

@Composable
internal fun TaskListScreen(state: TaskListUiState.Ready, onAction: (TaskListAction) -> Unit, links: TaskListLinks) {
    val pager = rememberPagerState { state.days.size }
    val paint = rememberTaskPaint(state.colors)
    val host = remember { SnackbarHostState() }
    if (state.backupFailed) BackupFailedNotice(host, onSeen = { onAction(TaskListAction.BackupFailureSeen) }, links.onSettings)
    // Nach dem Speichern steht die Aufgabe vielleicht an einem anderen Tag. Dann geht es dorthin.
    LaunchedEffect(state.lastStep) {
        val day = (state.lastStep as? LastStep.Saved)?.day ?: return@LaunchedEffect
        val page = state.days.indexOfFirst { page -> page.day?.let { it >= day } == true }
        pager.animateScrollToPage(if (page < 0) state.days.lastIndex else page)
    }
    Scaffold(
        containerColor = RegisterColors.page,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopArea(state, pager, onAction, links.onSettings) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // "Später" hat keinen Tag. Dort beginnt es mit dem ersten, der keine eigene Karte hat.
                    val day = state.days.getOrNull(pager.currentPage)?.day
                    links.onNewTask(day ?: state.today.plusDays(state.days.size - 1L))
                },
                shape = CircleShape,
                modifier = Modifier.size(64.dp),
            ) {
                Icon(
                    painter = painterResource(DesignR.drawable.ic_add),
                    contentDescription = stringResource(R.string.tasks_new),
                    modifier = Modifier.size(28.dp),
                )
            }
        },
        snackbarHost = {
            UndoSnackbarHost(
                lastStep = state.lastStep,
                onUndo = { onAction(TaskListAction.Undo(it)) },
                onExpired = { onAction(TaskListAction.UndoExpired(it)) },
                today = state.today,
                host = host,
            )
        },
    ) { insets ->
        HorizontalPager(
            state = pager,
            modifier = Modifier.padding(top = insets.calculateTopPadding()).consumeWindowInsets(insets).fillMaxSize(),
            // Um Mitternacht rückt alles eine Karte vor. Die offene bleibt dabei offen.
            key = { state.days.getOrNull(it)?.day?.toString() ?: "später $it" },
        ) { page ->
            val tasks = state.days.getOrNull(page)?.tasks.orEmpty()
            Column {
                if (page == 0) {
                    val place = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)).padding(horizontal = 12.dp).padding(top = 12.dp)
                    if (state.testMode.on) TestModeCard(state.testMode.daysAhead, state.today, links.onTestMode, place)
                    if (state.pausedUntil != null) PauseCard(state.pausedUntil, state.today, links.onPause, place)
                }
                if (tasks.isEmpty()) {
                    EmptyDay(stringResource(if (state.hasTasks) R.string.tasks_empty_day else R.string.tasks_empty))
                } else {
                    TaskList(tasks, paint, state.icons.style, onAction, links.onEditTask, bottom = insets.calculateBottomPadding())
                }
            }
        }
    }
}

/** Einmal. Danach steht es nur noch in den Einstellungen. */
@Composable
private fun BackupFailedNotice(host: SnackbarHostState, onSeen: () -> Unit, onLook: () -> Unit) {
    val message = stringResource(R.string.tasks_auto_backup_failed_message)
    val look = stringResource(R.string.tasks_auto_backup_look)
    LaunchedEffect(Unit) {
        val result = host.showSnackbar(message, look, duration = SnackbarDuration.Long)
        onSeen()
        if (result == SnackbarResult.ActionPerformed) onLook()
    }
}

@Composable
private fun EmptyDay(text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TaskList(
    tasks: List<PlannedTask>,
    paint: TaskPaint,
    iconStyle: IconStyle,
    onAction: (TaskListAction) -> Unit,
    onEditTask: (Long) -> Unit,
    bottom: Dp,
) {
    val listState = rememberLazyListState()
    val shownStyle = iconStyle.takeIf { tasks.any { it.task.icon?.known != null } }
    val glide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    // Sonst läuft die Liste einer Karte hinterher, die beim Abhaken nach unten wandert.
    // Nur bei neuer Reihenfolge, damit nichts ein laufendes Scrollen abbricht.
    val order = tasks.map { it.task.id }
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
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = 12.dp),
        // Die Karten laufen bis zum unteren Rand durch. Am Ende bleibt Platz für den Plus-Knopf.
        contentPadding = PaddingValues(top = 12.dp, bottom = bottom + 96.dp),
        verticalArrangement = Arrangement.spacedBy(SegmentGap),
    ) {
        items(tasks, key = { it.task.id }, contentType = { "task" }) { item ->
            TaskCard(
                item = item,
                paint = paint,
                iconStyle = shownStyle,
                onToggle = {
                    val done = item.mark == Mark.DONE
                    onAction(if (done) TaskListAction.Uncomplete(item.task) else TaskListAction.Complete(item.task))
                },
                onOpen = { onEditTask(item.task.id) },
                modifier = Modifier.animateItem(placementSpec = glide),
            )
        }
    }
}

/** Bleibt beim Scrollen stehen: Titel, Filter und Registerkarten. */
@Composable
private fun TopArea(
    state: TaskListUiState.Ready,
    pager: PagerState,
    onAction: (TaskListAction) -> Unit,
    onSettings: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RegisterColors.backdrop)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 56.dp).padding(start = 20.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.tasks_title),
                style = MaterialTheme.typography.titleLarge,
                color = RegisterColors.onBackdrop,
                modifier = Modifier.weight(1f),
            )
            Menu(onSettings)
        }
        if (state.categories.isNotEmpty()) Filter(state, onAction)
        RegisterTabs(
            labels = state.days.map { tabText(it.day, state.today) },
            selected = pager.targetPage.coerceAtMost(state.days.lastIndex),
            onSelect = { scope.launch { pager.animateScrollToPage(it) } },
        )
    }
}

@Composable
private fun Menu(onSettings: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }, modifier = Modifier.size(48.dp)) {
            Icon(
                painter = painterResource(DesignR.drawable.ic_more),
                contentDescription = stringResource(R.string.tasks_more),
                tint = RegisterColors.onBackdrop,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tasks_settings)) },
                onClick = {
                    open = false
                    onSettings()
                },
            )
        }
    }
}

@Composable
private fun Filter(state: TaskListUiState.Ready, onAction: (TaskListAction) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Choice(stringResource(R.string.tasks_filter_all), selected = state.category == null) {
            onAction(TaskListAction.Filter(null))
        }
        state.categories.forEach { name ->
            val selected = name == state.category
            val look = state.icons.looks[name]
            val disc: (@Composable () -> Unit)? = if (look == null) null else { { CategoryDisc(look, state.icons.style, 28.dp) } }
            Choice(name, selected, disc) { onAction(TaskListAction.Filter(if (selected) null else name)) }
        }
    }
}
