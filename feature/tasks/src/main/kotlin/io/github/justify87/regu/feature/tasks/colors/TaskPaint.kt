package io.github.justify87.regu.feature.tasks.colors

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.designsystem.Signal
import io.github.justify87.regu.core.designsystem.SignalSet
import io.github.justify87.regu.core.designsystem.SignalSets
import io.github.justify87.regu.core.designsystem.SignalStrength
import io.github.justify87.regu.core.designsystem.blend
import io.github.justify87.regu.core.designsystem.oklch
import io.github.justify87.regu.core.designsystem.signal
import io.github.justify87.regu.core.designsystem.toOklch
import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.core.domain.Gradient
import io.github.justify87.regu.core.domain.Mark
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.PlannedTask
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.Stop
import io.github.justify87.regu.core.domain.Strength
import io.github.justify87.regu.core.domain.TaskColors

/** Die eingestellten Farben, fertig zum Anwenden. [primary] gibt der Vorlage "Ein Ton" ihren Farbton. */
internal class TaskPaint(val colors: TaskColors, primary: Color, private val paper: Color) {
    val gradient: Gradient = colors.own.takeIf { colors.palette == Palette.OWN } ?: colors.palette.gradient(primary)

    /** Ab wie vielen Tagen zu spät jede Farbe gilt. */
    val days: List<Int> = gradient.days(colors.lastAfter)

    val inRing: Boolean = colors.place == ColorPlace.RING

    /** Ohne Farbe `null`. */
    fun of(item: PlannedTask): Signal? = when {
        colors.place == ColorPlace.OFF || item.mark == Mark.ENDED -> null
        item.mark == Mark.DONE -> show(colors.done)
        item.paused -> null
        else -> {
            val urgency = item.urgency
            if (urgency == null) show(gradient.upcoming) else late(colors.lateness(urgency))
        }
    }

    fun late(days: Float): Signal? = colors.colorAt(days, gradient).let { show(blend(it.from?.color, it.to?.color, it.part, paper)) }

    fun show(shade: Shade?): Signal? = show(shade?.color)

    private fun show(color: Color?): Signal? = color?.let { signal(it, paper, colors.strength.signal) }
}

@Composable
internal fun rememberTaskPaint(colors: TaskColors): TaskPaint {
    val primary = MaterialTheme.colorScheme.primary
    val paper = RegisterColors.page
    return remember(colors, primary, paper) { TaskPaint(colors, primary, paper) }
}

internal val Shade.color: Color get() = oklch(light, chroma, hue)

internal fun Color.toShade(): Shade = toOklch().let { (light, chroma, hue) -> Shade(light, chroma, hue) }

private fun Palette.gradient(primary: Color): Gradient = when (this) {
    Palette.WARM, Palette.OWN -> SignalSets.warm // Eigene Farben gibt es hier noch nicht.
    Palette.TRAFFIC -> SignalSets.traffic
    Palette.SUNSET -> SignalSets.sunset
    Palette.BLUE_ORANGE -> SignalSets.blueOrange
    Palette.ONE_TONE -> SignalSets.oneTone(primary)
}.toGradient()

private fun SignalSet.toGradient() = Gradient(upcoming?.toShade(), stops.map { (at, color) -> Stop(at, color.toShade()) })

private val Strength.signal: SignalStrength
    get() = when (this) {
        Strength.SOFT -> SignalStrength.SOFT
        Strength.MEDIUM -> SignalStrength.MEDIUM
        Strength.STRONG -> SignalStrength.STRONG
    }
