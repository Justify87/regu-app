package io.github.justify87.regu.feature.tasks.colors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.ColorSlider
import io.github.justify87.regu.core.designsystem.SignalSets
import io.github.justify87.regu.core.designsystem.oklch
import io.github.justify87.regu.core.domain.Gradient
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.ChoiceSheet
import io.github.justify87.regu.feature.tasks.R
import kotlin.math.abs
import io.github.justify87.regu.core.designsystem.R as DesignR

private val Swatches = SignalSets.swatches.map { it.toShade() }

/** Ganz ohne Buntheit bliebe der Farbton-Regler wirkungslos. */
private const val GREYISH = 0.05f
private const val COLORFUL = 0.13f

/** [room] ist der Platz unter der Vorschau. Mehr nimmt sich das Blatt nicht. */
@Composable
internal fun ColorSheets(open: Int, paint: TaskPaint, change: ((TaskColors) -> TaskColors) -> Unit, room: Dp?, onClosed: () -> Unit) {
    when {
        open == MEASURE -> MeasureSheet(paint, change, room, onClosed)
        open <= paint.gradient.stops.lastIndex -> ColorSheet(open, paint, change, room, onClosed)
    }
}

/** Jede Änderung gilt sofort, oben in der Vorschau zu sehen. */
@Composable
private fun ColorSheet(slot: Int, paint: TaskPaint, change: ((TaskColors) -> TaskColors) -> Unit, room: Dp?, onClosed: () -> Unit) {
    val gradient = paint.gradient
    val now = when (slot) {
        DONE -> paint.colors.done
        UPCOMING -> gradient.upcoming
        else -> gradient.stops[slot].shade
    }
    val put: (Shade?) -> Unit = { new -> change { it.with(slot, new, gradient) } }
    val title = when (slot) {
        DONE -> stringResource(R.string.tasks_colors_done)
        UPCOMING -> stringResource(R.string.tasks_colors_upcoming)
        else -> stopName(slot, paint.days)
    }
    // Entfernt wird erst, wenn das Blatt zu ist. Sonst zeigte es beim Zugleiten schon die nächste Farbe.
    var remove by remember { mutableStateOf(false) }
    val closed = {
        if (remove) change { it.removeStop(gradient, slot) }
        onClosed()
    }
    ChoiceSheet(title, closed, room) { close ->
        SwatchGrid(now, paint, put)
        val base = now ?: Swatches.first()
        ColorSlider(
            label = stringResource(R.string.tasks_colors_hue),
            value = base.hue,
            range = 0f..360f,
            colorAt = { oklch(0.75f, 0.14f, it) },
            onChange = { put(base.copy(hue = it, chroma = if (base.chroma < GREYISH) COLORFUL else base.chroma)) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        ColorSlider(
            label = stringResource(R.string.tasks_colors_light),
            value = base.light,
            range = 0.3f..0.95f,
            colorAt = { oklch(it, base.chroma, base.hue) },
            onChange = { put(base.copy(light = it)) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            key = base.chroma to base.hue,
        )
        if (slot > 0) DayOfStop(slot, paint.days, title) { day -> change { it.moveStop(gradient, slot, day) } }
        if (slot <= 0) {
            ChoiceRow(stringResource(R.string.tasks_colors_none), selected = now == null, onClick = { put(null) })
        } else if (gradient.stops.size > Gradient.STOPS.first) {
            ChoiceRow(
                text = stringResource(R.string.tasks_colors_remove),
                selected = false,
                onClick = {
                    remove = true
                    close()
                },
                icon = DesignR.drawable.ic_remove,
            )
        }
    }
}

private fun TaskColors.with(slot: Int, shade: Shade?, shown: Gradient): TaskColors = when (slot) {
    DONE -> copy(done = shade)
    UPCOMING -> edit(shown) { it.copy(upcoming = shade) }
    else -> edit(shown) { it.copy(stops = it.stops.mapIndexed { index, stop -> if (index == slot) stop.copy(shade = shade) else stop }) }
}

@Composable
private fun DayOfStop(index: Int, days: List<Int>, text: String, onMove: (Int) -> Unit) {
    val day = days[index]
    val first = if (index == days.lastIndex) TaskColors.LAST_AFTER.first else 1
    Stepper(
        text = text,
        earlier = day > maxOf(days[index - 1] + 1, first),
        later = day < (days.getOrNull(index + 1)?.minus(1) ?: TaskColors.LAST_AFTER.last),
        onEarlier = { onMove(day - 1) },
        onLater = { onMove(day + 1) },
    )
}

@Composable
private fun SwatchGrid(now: Shade?, paint: TaskPaint, onPick: (Shade) -> Unit) {
    val names = stringArrayResource(R.array.tasks_colors_swatches)
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Swatches.withIndex().chunked(6).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { (index, shade) ->
                    val selected = now != null && now isLike shade
                    val signal = paint.show(shade) ?: return@forEach
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(if (selected) 12.dp else 24.dp))
                            .background(signal.color)
                            .selectable(selected, role = Role.Button, onClick = { onPick(shade) })
                            .semantics { contentDescription = names[index] },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) Icon(painterResource(DesignR.drawable.ic_check), null, tint = signal.ink)
                    }
                }
            }
        }
    }
}

private infix fun Shade.isLike(other: Shade) = abs(light - other.light) < 0.004f && abs(chroma - other.chroma) < 0.004f && abs(hue - other.hue) < 1.5f

@Composable
private fun MeasureSheet(paint: TaskPaint, change: ((TaskColors) -> TaskColors) -> Unit, room: Dp?, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_colors_measure_title), onClosed, room) { close ->
        val rhythm = paint.colors.copy(fixedDays = false)
        val (week, month, year) = listOf(7, 30, 365).map { interval ->
            rhythm.lastAfterFor(interval, paint.gradient).let { pluralStringResource(R.plurals.tasks_colors_days, it, it) }
        }
        val pick: (Boolean) -> Unit = { fixed ->
            change { it.copy(fixedDays = fixed) }
            close()
        }
        ChoiceRow(
            text = stringResource(R.string.tasks_colors_measure_rhythm),
            selected = !paint.colors.fixedDays,
            onClick = { pick(false) },
            below = stringResource(R.string.tasks_colors_measure_rhythm_explain, week, month, year),
        )
        ChoiceRow(
            text = stringResource(R.string.tasks_colors_measure_days),
            selected = paint.colors.fixedDays,
            onClick = { pick(true) },
            below = stringResource(R.string.tasks_colors_measure_days_explain, week),
        )
    }
