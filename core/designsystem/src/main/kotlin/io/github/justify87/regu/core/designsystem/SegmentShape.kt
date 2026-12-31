package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp

/** Abstand zwischen Karten, die zusammen einen Block bilden. */
val SegmentGap = 3.dp

/**
 * Außen stark gerundet, innen kaum: Untereinander wirken die Karten wie ein Block.
 * Wechselt eine Karte ihren Platz, verformen sich die Ecken mit.
 */
@Composable
fun segmentShape(index: Int, count: Int): Shape {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Dp>()
    val top by animateDpAsState(if (index == 0) 28.dp else 6.dp, spec, label = "oben")
    val bottom by animateDpAsState(if (index == count - 1) 28.dp else 6.dp, spec, label = "unten")
    // Die Feder schwingt über, negative Ecken gibt es aber nicht.
    val t = top.coerceAtLeast(0.dp)
    val b = bottom.coerceAtLeast(0.dp)
    return RoundedCornerShape(topStart = t, topEnd = t, bottomStart = b, bottomEnd = b)
}
