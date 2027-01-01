package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class OptionLook {
    /** Gewählt: kräftig gefüllt, wie "Alle" im Filter. */
    FILLED,

    /** Gewählt: in der Farbe des Kopfes. Für die gröbere Auswahl über einer feineren. */
    TONAL,

    /** Wie [FILLED], ohne Fläche, solange es nicht gewählt ist. Für Raster. */
    BARE,
}

/** Eine von mehreren Auswahlen. Gewählt wird sie eckiger. [description] ist für die Vorlesehilfe, etwa "Sonntag" statt "So". */
@Composable
fun OptionChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    look: OptionLook = OptionLook.FILLED,
    description: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val container by animateColorAsState(
        targetValue = when {
            !selected -> if (look == OptionLook.BARE) Color.Transparent else scheme.surfaceContainerHigh
            look == OptionLook.TONAL -> scheme.primaryContainer
            else -> scheme.primary
        },
        animationSpec = motion.fastEffectsSpec(),
        label = "Auswahl",
    )
    val corner by animateDpAsState(if (selected) 12.dp else 24.dp, motion.fastSpatialSpec(), label = "Form")
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(corner.coerceAtLeast(0.dp)))
            .background(container)
            .selectable(selected, role = Role.Button, onClick = onClick)
            .semantics { if (description != null) contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp),
            style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = when {
                !selected -> scheme.onSurface
                look == OptionLook.TONAL -> scheme.onPrimaryContainer
                else -> scheme.onPrimary
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/**
 * Füllt jede Zeile ganz aus, möglichst alle Stücke gleich breit. Braucht eines mehr, bekommt es mehr.
 * Was bei großer Schrift nicht mehr passt, rutscht in die nächste Zeile.
 */
@Composable
fun Segments(modifier: Modifier = Modifier, gap: Dp = 4.dp, content: @Composable () -> Unit) {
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
            val free = width - space * (row.size - 1)
            val even = row.all { wishes[it] <= free / row.size }
            val spare = if (even) free else free - row.sumOf { wishes[it] }
            val widths = row.mapIndexed { place, index ->
                (if (even) 0 else wishes[index]) + spare / row.size + if (place < spare % row.size) 1 else 0
            }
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
