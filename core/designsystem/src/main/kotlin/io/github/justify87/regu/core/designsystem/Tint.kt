package io.github.justify87.regu.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Feste Farben statt derer des Handys. Ausgangspunkt ist das Violett von Material: Jede Farbe behält ihre Helligkeit
 * und damit ihre Lesbarkeit, nur der Farbton wird gedreht. [hue] in Grad (Oklab), [strength] gegenüber dem Violett.
 */
enum class Tint(private val hue: Double, private val strength: Double) {
    TURQUOISE(205.0, 0.55),
    GREEN(150.0, 0.6),
    VIOLET(300.0, 0.85),
    GREY(280.0, 0.1),
    ;

    fun scheme(dark: Boolean): ColorScheme = with(if (dark) darkColorScheme() else lightColorScheme()) {
        copy(
            primary = primary.turned(),
            onPrimary = onPrimary.turned(),
            primaryContainer = primaryContainer.turned(),
            onPrimaryContainer = onPrimaryContainer.turned(),
            inversePrimary = inversePrimary.turned(),
            secondary = secondary.turned(),
            onSecondary = onSecondary.turned(),
            secondaryContainer = secondaryContainer.turned(),
            onSecondaryContainer = onSecondaryContainer.turned(),
            tertiary = tertiary.turned(),
            onTertiary = onTertiary.turned(),
            tertiaryContainer = tertiaryContainer.turned(),
            onTertiaryContainer = onTertiaryContainer.turned(),
            background = background.turned(),
            onBackground = onBackground.turned(),
            surface = surface.turned(),
            onSurface = onSurface.turned(),
            surfaceVariant = surfaceVariant.turned(),
            onSurfaceVariant = onSurfaceVariant.turned(),
            surfaceTint = surfaceTint.turned(),
            inverseSurface = inverseSurface.turned(),
            inverseOnSurface = inverseOnSurface.turned(),
            outline = outline.turned(),
            outlineVariant = outlineVariant.turned(),
            surfaceBright = surfaceBright.turned(),
            surfaceDim = surfaceDim.turned(),
            surfaceContainer = surfaceContainer.turned(),
            surfaceContainerHigh = surfaceContainerHigh.turned(),
            surfaceContainerHighest = surfaceContainerHighest.turned(),
            surfaceContainerLow = surfaceContainerLow.turned(),
            surfaceContainerLowest = surfaceContainerLowest.turned(),
        )
    }

    private fun Color.turned(): Color {
        val (light, a, b) = convert(ColorSpaces.Oklab)
        val chroma = hypot(a.toDouble(), b.toDouble()) * strength
        val angle = Math.toRadians(hue)
        return Color(light, (chroma * cos(angle)).toFloat(), (chroma * sin(angle)).toFloat(), alpha, ColorSpaces.Oklab)
            .convert(ColorSpaces.Srgb)
    }
}
