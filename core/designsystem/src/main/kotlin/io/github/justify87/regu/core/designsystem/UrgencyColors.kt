package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** Gelb, Orange, Rot. Im dunklen Theme etwas satter, damit sie leuchten ohne zu blenden. */
private val LightSignals = listOf(Color(0xFFFFD65C), Color(0xFFFFA552), Color(0xFFFF7A6B))
private val DarkSignals = listOf(Color(0xFFF7C63F), Color(0xFFFA9438), Color(0xFFF9695A))
internal val OnSignal = Color(0xFF1C1210)

data class UrgencyColors(val container: Color, val content: Color)

/** [heat]: unter 1 neutral, 1 Gelb, 2 Orange, 3 Rot, dazwischen fließend. Änderungen blenden weich über. */
@Composable
fun urgencyColors(heat: Float): UrgencyColors {
    val scheme = MaterialTheme.colorScheme
    val calm = heat < 1f
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val container by animateColorAsState(
        targetValue = if (calm) scheme.surfaceContainerHigh else signalColor(heat, dark = scheme.surface.luminance() < 0.5f),
        animationSpec = spec,
        label = "Fläche",
    )
    val content by animateColorAsState(if (calm) scheme.onSurface else OnSignal, spec, label = "Schrift")
    return UrgencyColors(container, content)
}

internal fun signalColor(heat: Float, dark: Boolean): Color {
    val signals = if (dark) DarkSignals else LightSignals
    val position = (heat - 1f).coerceIn(0f, signals.lastIndex.toFloat())
    val from = position.toInt().coerceAtMost(signals.lastIndex - 1)
    return lerp(signals[from], signals[from + 1], position - from)
}
