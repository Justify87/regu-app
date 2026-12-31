package io.github.justify87.regu.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Schwarze Schrift hat auf allen drei Farben samt Zwischentönen mindestens 4,5 zu 1 Kontrast. */
private val Signals = listOf(Color(0xFFFFD54F), Color(0xFFFF9F43), Color(0xFFFF6B5E))
private val OnSignal = Color(0xFF1C1B1F)

data class UrgencyColors(val container: Color, val content: Color)

/** [heat]: unter 1 neutral, 1 Gelb, 2 Orange, 3 Rot, dazwischen fließend. */
@Composable
fun urgencyColors(heat: Float): UrgencyColors {
    if (heat < 1f) {
        val scheme = MaterialTheme.colorScheme
        return UrgencyColors(scheme.surfaceContainerHighest, scheme.onSurface)
    }
    val position = (heat - 1f).coerceAtMost(Signals.lastIndex.toFloat())
    val from = position.toInt().coerceAtMost(Signals.lastIndex - 1)
    return UrgencyColors(lerp(Signals[from], Signals[from + 1], position - from), OnSignal)
}
