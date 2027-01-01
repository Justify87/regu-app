package io.github.justify87.regu.feature.tasks.colors

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.justify87.regu.core.designsystem.DoneMark
import io.github.justify87.regu.core.designsystem.OptionChip
import io.github.justify87.regu.core.designsystem.OptionLook
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.designsystem.Segments
import io.github.justify87.regu.core.designsystem.Signal
import io.github.justify87.regu.core.designsystem.taskLook
import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.RoundButton
import io.github.justify87.regu.feature.tasks.settings.Line
import io.github.justify87.regu.core.designsystem.R as DesignR

/** Fünf Beispielaufgaben, von "noch nicht dran" bis zur letzten Farbe. [withDone] zeigt statt der ersten eine erledigte. */
@Composable
internal fun Preview(paint: TaskPaint, withDone: Boolean, modifier: Modifier = Modifier) {
    val names = stringArrayResource(R.array.tasks_colors_samples)
    val last = paint.days.last()
    val late = listOf(1, (last + 1) / 2, last).distinct()
    Surface(modifier.fillMaxWidth(), RoundedCornerShape(20.dp), RegisterColors.page) {
        Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (withDone) {
                PreviewCard(paint, paint.show(paint.colors.done), names[0], stringResource(R.string.tasks_colors_sample_done), done = true)
            } else {
                PreviewCard(paint, paint.show(paint.gradient.upcoming), names[0], stringResource(R.string.tasks_colors_sample_upcoming))
            }
            PreviewCard(paint, paint.late(0f), names[1], stringResource(R.string.tasks_day_today))
            late.forEachIndexed { index, days ->
                val name = names[names.size - late.size + index]
                PreviewCard(paint, paint.late(days.toFloat()), name, pluralStringResource(R.plurals.tasks_colors_late, days, days))
            }
        }
    }
}

@Composable
private fun PreviewCard(paint: TaskPaint, signal: Signal?, name: String, state: String, done: Boolean = false) {
    val look = taskLook(signal.takeIf { paint.colors.place != ColorPlace.OFF }, paint.inRing)
    Surface(Modifier.fillMaxWidth(), RoundedCornerShape(12.dp), look.container, look.content) {
        Row(
            modifier = Modifier.heightIn(min = 36.dp).padding(horizontal = 10.dp).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DoneMark(done, look)
            Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(state, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Überschrift ohne Fläche darunter, sonst wie bei [io.github.justify87.regu.feature.tasks.settings.Group]. */
@Composable
internal fun GroupTitle(text: String) = Text(
    text = text,
    style = MaterialTheme.typography.titleMedium,
    color = RegisterColors.onBackdrop,
    modifier = Modifier.padding(start = 28.dp, top = 20.dp, bottom = 8.dp).semantics { heading() },
)

/** Drei nebeneinander, bei großer Schrift zwei. */
@Composable
internal fun <T> ColumnScope.Tiles(items: List<T>, tile: @Composable (T, Modifier) -> Unit) {
    val columns = if (LocalDensity.current.fontScale > 1.4f) 2 else 3
    items.chunked(columns).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { tile(it, Modifier.weight(1f)) } }
    }
}

/** Ohne [paint] gibt es die eigenen Farben noch nicht. */
@Composable
internal fun PaletteTile(name: String, paint: TaskPaint?, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (selected) 12.dp else 20.dp))
            .background(if (selected) scheme.primaryContainer else RegisterColors.group)
            .selectable(selected, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (paint != null) Strip(paint, Modifier.fillMaxWidth()) else Spacer(Modifier.fillMaxWidth().height(22.dp).dashed(8.dp, scheme.onSurfaceVariant))
        Text(
            text = name,
            style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/** Der Verlauf in fünf Feldern. */
@Composable
internal fun Strip(paint: TaskPaint, modifier: Modifier = Modifier) {
    Row(modifier.height(22.dp).clip(RoundedCornerShape(8.dp))) {
        for (part in 0..4) Box(Modifier.weight(1f).fillMaxHeight().background(paint.late(paint.days.last() * part / 4f)?.color ?: Color.Transparent))
    }
}

/** Die Farbe jedes einzelnen Tages, bei vielen Tagen als Band. Zum Ansehen, die Zeilen darunter sagen dasselbe in Worten. */
@Composable
internal fun Ramp(paint: TaskPaint) {
    val last = paint.days.last()
    val single = last < 12 / LocalDensity.current.fontScale
    val height = with(LocalDensity.current) { 24.sp.toDp() } + 8.dp
    val cells = if (single) (0..last).map { it.toFloat() } else (0..24).map { it * last / 24f }
    Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp).clearAndSetSemantics {}) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
            horizontalArrangement = Arrangement.spacedBy(if (single) 3.dp else 0.dp),
        ) {
            cells.forEach { day ->
                val signal = paint.late(day)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(height)
                        .clip(RoundedCornerShape(if (single) 8.dp else 0.dp))
                        .background(signal?.color ?: Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    if (single) Text(day.toInt().toString(), style = MaterialTheme.typography.bodyLarge, color = signal?.ink ?: Color.Unspecified, maxLines = 1)
                }
            }
        }
        Row(Modifier.padding(top = 6.dp)) {
            val weekly = if (paint.colors.fixedDays) R.string.tasks_colors_days_late else R.string.tasks_colors_days_late_weekly
            val text = if (single) stringResource(weekly) else stringResource(R.string.tasks_colors_days_range, last, stringResource(weekly))
            Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Eine Farbe, die sich antippen und ändern lässt. */
@Composable
internal fun ColorLine(signal: Signal?, name: String, onClick: () -> Unit) = Line(
    start = { ColorDot(signal?.color) },
    name = name,
    below = if (signal == null) stringResource(R.string.tasks_colors_none) else null,
    modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
)

@Composable
private fun ColorDot(color: Color?) {
    val line = MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        Modifier.size(40.dp).then(
            // Der feine Rand hält auch helle Farben auf heller Fläche sichtbar.
            if (color == null) Modifier.dashed(20.dp, line) else Modifier.clip(CircleShape).background(color).border(1.dp, line.copy(alpha = 0.25f), CircleShape),
        ),
    )
}

/** Gestrichelt umrandet: Hier ist noch nichts. */
private fun Modifier.dashed(corner: Dp, color: Color) = drawBehind {
    val width = 2.dp.toPx()
    val dash = 5.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(width / 2, width / 2),
        size = Size(size.width - width, size.height - width),
        cornerRadius = CornerRadius(corner.toPx() - width / 2),
        style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
    )
}

/** Zwei oder drei Möglichkeiten nebeneinander. */
@Composable
internal fun <T> Options(options: List<Pair<T, Int>>, selected: T?, onSelect: (T) -> Unit) =
    Segments(Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp)) {
        options.forEach { (value, name) ->
            OptionChip(stringResource(name), value == selected, { onSelect(value) }, look = OptionLook.TONAL)
        }
    }

/** Ein Tag früher oder später. */
@Composable
internal fun Stepper(text: String, earlier: Boolean, later: Boolean, onEarlier: () -> Unit, onLater: () -> Unit) = Row(
    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    RoundButton(DesignR.drawable.ic_remove, stringResource(R.string.tasks_colors_earlier), onEarlier, enabled = earlier)
    Spacer(Modifier.width(4.dp))
    RoundButton(DesignR.drawable.ic_add, stringResource(R.string.tasks_colors_later), onLater, enabled = later)
}
