package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class OptionState {
    PLAIN,

    /** Gestrichelt: gilt, solange niemand etwas anderes wählt. */
    SUGGESTED,

    /** Getönt mit Rand. Voll gefüllt ist auf einer Seite nur der Hauptknopf. */
    SELECTED,
}

enum class OptionLook { FILLED, OUTLINED, BARE }

/** Eine von mehreren Auswahlen. [inCard]: steht auf einer getönten Fläche und hebt sich hell davon ab. */
@Composable
fun OptionChip(
    text: String,
    state: OptionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    look: OptionLook = OptionLook.FILLED,
    inCard: Boolean = false,
    segment: Boolean = false,
    padding: Dp = 14.dp,
    description: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val plain = when {
        look != OptionLook.FILLED -> Color.Transparent
        inCard -> scheme.surface
        else -> scheme.surfaceContainerHigh
    }
    val container by animateColorAsState(
        targetValue = when (state) {
            OptionState.PLAIN -> plain
            OptionState.SUGGESTED -> Color.Transparent
            OptionState.SELECTED -> scheme.primaryContainer
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "Auswahl",
    )
    val shape = if (segment && state == OptionState.PLAIN) SegmentShape else CircleShape
    val edge = when {
        state == OptionState.SELECTED -> Modifier.border(2.dp, scheme.primary, shape)
        state == OptionState.SUGGESTED -> Modifier.dashedBorder(scheme.primary)
        look == OptionLook.OUTLINED -> Modifier.border(1.dp, scheme.outlineVariant, shape)
        else -> Modifier
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(container)
            .then(edge)
            .selectable(state == OptionState.SELECTED, role = Role.Button, onClick = onClick)
            .semantics { if (description != null) stateDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(PaddingValues(horizontal = padding, vertical = 4.dp)),
            style = if (state == OptionState.PLAIN) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.labelLarge,
            color = when (state) {
                OptionState.PLAIN -> scheme.onSurface
                OptionState.SUGGESTED -> scheme.primary
                OptionState.SELECTED -> scheme.onPrimaryContainer
            },
            textAlign = TextAlign.Center,
        )
    }
}

private val SegmentShape = RoundedCornerShape(12.dp)

private fun Modifier.dashedBorder(color: Color) = drawBehind {
    val stroke = 2.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius((size.minDimension - stroke) / 2),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))),
    )
}

/**
 * Füllt jede Zeile ganz aus. Jedes Stück bekommt, was sein Text braucht, und gleich viel vom Rest.
 * Was bei großer Schrift nicht mehr passt, rutscht in die nächste Zeile.
 */
@Composable
fun Segments(modifier: Modifier = Modifier, gap: Dp = 3.dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { items, constraints ->
        val space = gap.roundToPx()
        val width = constraints.maxWidth
        val wishes = items.map { it.maxIntrinsicWidth(Constraints.Infinity).coerceAtMost(width) }
        val rows = mutableListOf(mutableListOf<Int>())
        items.indices.forEach { index ->
            val used = rows.last().sumOf { wishes[it] + space }
            if (rows.last().isNotEmpty() && used + wishes[index] > width) rows += mutableListOf<Int>()
            rows.last() += index
        }
        val placed = rows.map { row ->
            val spare = width - row.sumOf { wishes[it] } - space * (row.size - 1)
            val widths = row.mapIndexed { place, index -> wishes[index] + spare / row.size + if (place < spare % row.size) 1 else 0 }
            val height = row.indices.maxOf { items[row[it]].minIntrinsicHeight(widths[it]) }
            row.indices.map { items[row[it]].measure(Constraints(widths[it], widths[it], height)) }
        }
        val height = placed.sumOf { row -> row.maxOf { it.height } } + space * (placed.size - 1)
        layout(width, height) {
            var y = 0
            placed.forEach { row ->
                var x = 0
                row.forEach {
                    it.placeRelative(x, y)
                    x += it.width + space
                }
                y += row.maxOf { it.height } + space
            }
        }
    }
}
