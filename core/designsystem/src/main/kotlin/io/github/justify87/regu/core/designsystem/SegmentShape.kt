package io.github.justify87.regu.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Abstand zwischen Karten, die zusammen einen Block bilden. */
val SegmentGap = 3.dp

/** Außen stark gerundet, innen kaum: Untereinander wirken die Karten wie ein Block. */
fun segmentShape(index: Int, count: Int): Shape {
    val top = if (index == 0) 28.dp else 6.dp
    val bottom = if (index == count - 1) 28.dp else 6.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
