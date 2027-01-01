package io.github.justify87.regu.feature.tasks.colors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.core.domain.Gradient
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Strength
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.PageTitle
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.settings.Group
import io.github.justify87.regu.feature.tasks.settings.SettingLine
import io.github.justify87.regu.core.designsystem.R as DesignR

/** Was gerade im Blatt steht: eine Farbe des Verlaufs (ab 0) oder eines davon. */
internal const val UPCOMING = -1
internal const val DONE = -2
internal const val MEASURE = -3

/** In niedrigen Fenstern, etwa quer, würde eine feste Vorschau alles andere verdrängen. Große Schrift braucht mehr. */
private fun Density.roomForPreview(window: Int) = window.toDp() >= 400.dp + 200.dp * fontScale

@Composable
internal fun TaskColorsRoute(onBack: () -> Unit, viewModel: TaskColorsViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TaskColorsScreen(state, viewModel::onAction, onBack)
}

/** Die Vorschau im Kopf bleibt immer im Bild, auch über einem offenen Blatt. */
@Composable
internal fun TaskColorsScreen(state: TaskColorsUiState, onAction: (TaskColorsAction) -> Unit, onBack: () -> Unit) {
    var open by rememberSaveable { mutableStateOf<Int?>(null) }
    var previewEnd by remember { mutableFloatStateOf(0f) }
    val host = remember { SnackbarHostState() }
    val title = stringResource(R.string.tasks_colors)
    val ready = state as? TaskColorsUiState.Ready
    val paint = ready?.let { rememberTaskPaint(it.colors) }
    val window = LocalWindowInfo.current.containerSize.height
    val density = LocalDensity.current
    val fixed = density.roomForPreview(window)
    PaperPage(
        name = title,
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onBack) },
        title = {
            PageTitle(title)
            if (fixed && paint != null) {
                Preview(
                    paint = paint,
                    withDone = open == DONE,
                    modifier = Modifier.padding(top = 12.dp).onGloballyPositioned { previewEnd = it.boundsInWindow().bottom },
                )
            }
        },
        scroll = rememberScrollState(),
        snackbar = { SnackbarHost(host) },
        dimmed = fixed && open != null,
    ) {
        if (ready == null || paint == null) return@PaperPage
        if (!fixed) Preview(paint, withDone = false, Modifier.padding(horizontal = 12.dp))
        val change: ((TaskColors) -> TaskColors) -> Unit = { onAction(TaskColorsAction.Change(it)) }
        Palettes(ready.colors, paint.gradient, change)
        Stops(paint, onOpen = { open = it }) {
            open = ready.colors.newStopIn(paint.gradient)
            change { it.addStop(paint.gradient) }
        }
        Pace(paint, change, onMeasure = { open = MEASURE })
        Effect(paint, change, onDone = { open = DONE })
        val room = if (fixed) with(density) { (window - previewEnd).toDp() } - 12.dp else null
        open?.let { ColorSheets(it, paint, change, room, onClosed = { open = null }) }
    }
    ReplacedNotice(host, show = ready?.replaced != null && open == null, onAction)
}

@Composable
private fun ReplacedNotice(host: SnackbarHostState, show: Boolean, onAction: (TaskColorsAction) -> Unit) {
    val message = stringResource(R.string.tasks_colors_replaced)
    val undo = stringResource(R.string.tasks_undo)
    LaunchedEffect(show) {
        if (!show) return@LaunchedEffect
        val result = host.showSnackbar(message, undo, duration = SnackbarDuration.Long)
        onAction(if (result == SnackbarResult.ActionPerformed) TaskColorsAction.Undo else TaskColorsAction.UndoExpired)
    }
}

@Composable
private fun Palettes(colors: TaskColors, shown: Gradient, change: ((TaskColors) -> TaskColors) -> Unit) {
    GroupTitle(stringResource(R.string.tasks_colors_palettes))
    Column(Modifier.padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Tiles(Palette.entries) { palette, modifier ->
            val exists = palette != Palette.OWN || colors.own != null
            PaletteTile(
                name = stringResource(palette.label),
                // Der Entwurf eigener Farben ändert an den Vorlagen nichts.
                paint = if (exists) rememberTaskPaint(colors.copy(palette = palette, own = colors.own.takeIf { palette == Palette.OWN })) else null,
                selected = colors.palette == palette,
                onClick = { change { if (exists) it.copy(palette = palette) else it.edit(shown) { own -> own } } },
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun Stops(paint: TaskPaint, onOpen: (Int) -> Unit, onAdd: () -> Unit) = Group(stringResource(R.string.tasks_colors_gradient)) {
    Ramp(paint)
    ColorLine(paint.show(paint.gradient.upcoming), stringResource(R.string.tasks_colors_upcoming)) { onOpen(UPCOMING) }
    paint.gradient.stops.forEachIndexed { index, stop ->
        ColorLine(paint.show(stop.shade), stopName(index, paint.days)) { onOpen(index) }
    }
    if (paint.gradient.stops.size < Gradient.STOPS.last) {
        SettingLine(DesignR.drawable.ic_add, stringResource(R.string.tasks_colors_add), onClick = onAdd)
    }
}

/** "Heute dran" oder "Ab 2 Tagen zu spät". */
@Composable
internal fun stopName(index: Int, days: List<Int>): String =
    if (index == 0) stringResource(R.string.tasks_colors_today) else pluralStringResource(R.plurals.tasks_colors_late_from, days[index], days[index])

@Composable
private fun ColumnScope.Pace(paint: TaskPaint, change: ((TaskColors) -> TaskColors) -> Unit, onMeasure: () -> Unit) =
    Group(stringResource(R.string.tasks_colors_pace)) {
        val last = paint.days.last()
        Options(
            options = listOf(3 to R.string.tasks_colors_strict, 4 to R.string.tasks_colors_normal, 8 to R.string.tasks_colors_relaxed),
            selected = paint.colors.lastAfter,
        ) { days -> change { it.copy(lastAfter = days) } }
        Stepper(
            text = pluralStringResource(R.plurals.tasks_colors_last_from, last, last),
            earlier = last > maxOf(TaskColors.LAST_AFTER.first, paint.days.lastIndex),
            later = last < TaskColors.LAST_AFTER.last,
            onEarlier = { change { it.copy(lastAfter = TaskColors.earlierThan(last)) } },
            onLater = { change { it.copy(lastAfter = TaskColors.laterThan(last)) } },
        )
        SettingLine(
            icon = DesignR.drawable.ic_calendar,
            name = stringResource(R.string.tasks_colors_measure),
            now = stringResource(if (paint.colors.fixedDays) R.string.tasks_colors_measure_days else R.string.tasks_colors_measure_rhythm),
            onClick = onMeasure,
        )
    }

@Composable
private fun Effect(paint: TaskPaint, change: ((TaskColors) -> TaskColors) -> Unit, onDone: () -> Unit) = Group(stringResource(R.string.tasks_colors_effect)) {
    val colors = paint.colors
    Options(ColorPlace.entries.map { it to it.label }, colors.place) { new -> change { it.copy(place = new) } }
    Options(Strength.entries.map { it to it.label }, colors.strength) { new -> change { it.copy(strength = new) } }
    Options(listOf(false to R.string.tasks_colors_flowing, true to R.string.tasks_colors_steps), colors.inSteps) { new -> change { it.copy(inSteps = new) } }
    ColorLine(paint.show(colors.done), stringResource(R.string.tasks_colors_done), onDone)
}
