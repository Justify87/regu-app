package io.github.justify87.regu.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Die Farbe einer Aufgabe und die Schrift, die darauf lesbar ist. */
data class Signal(val color: Color, val ink: Color)

enum class SignalStrength { SOFT, MEDIUM, STRONG }

/** Fertige Farben: [stops] mit ihrer Lage zwischen dem Termin (0) und der letzten Farbe (1). */
class SignalSet(val upcoming: Color?, val stops: List<Pair<Float, Color>>)

object SignalSets {
    val warm = SignalSet(null, listOf(0f to Color(0xFFFFD65C), 0.5f to Color(0xFFFFA552), 1f to Color(0xFFFF7A6B)))

    val traffic = SignalSet(
        upcoming = Color(0xFFC4E8C9),
        stops = listOf(0f to Color(0xFF8FD39A), 0.35f to Color(0xFFFFD65C), 0.75f to Color(0xFFF0604F), 1f to Color(0xFF8C1D18)),
    )

    val sunset = SignalSet(
        upcoming = null,
        stops = listOf(0f to Color(0xFFFFE08A), 0.4f to Color(0xFFFF9D8A), 0.75f to Color(0xFFB0479A), 1f to Color(0xFF5B2A86)),
    )

    /** Auch bei Rot-Grün-Schwäche gut zu unterscheiden. */
    val blueOrange = SignalSet(
        upcoming = Color(0xFFD3E6F8),
        stops = listOf(0f to Color(0xFFA5CDF0), 0.4f to Color(0xFFF4DD8C), 0.75f to Color(0xFFE88A2A), 1f to Color(0xFF8A4300)),
    )

    /** Immer dunkler, im Farbton von [primary]. */
    fun oneTone(primary: Color): SignalSet {
        val (_, chroma, hue) = primary.toOklch()
        val strength = if (chroma < 0.03f) 0.01f else 0.1f
        return SignalSet(
            upcoming = null,
            stops = listOf(0f to oklch(0.9f, strength / 2, hue), 0.5f to oklch(0.72f, strength, hue), 1f to oklch(0.45f, strength * 1.2f, hue)),
        )
    }

    /** Zum Aussuchen, von Gelb bis Grau. */
    val swatches = listOf(
        Color(0xFFFFD65C), Color(0xFFFFA552), Color(0xFFFF7A6B), Color(0xFFC93A2E), Color(0xFF8C1D18), Color(0xFFF2A7C3),
        Color(0xFF8FD39A), Color(0xFF4C9A63), Color(0xFF7CC9CF), Color(0xFF8DB8F0), Color(0xFFA892E0), Color(0xFFB9BCC6),
    )
}

/** Helligkeit von 0 bis 1, Buntheit und Farbton in Grad. Nicht jede Mischung kann ein Bildschirm zeigen, siehe [shown]. */
fun oklch(light: Float, chroma: Float, hue: Float): Color {
    val angle = Math.toRadians(hue.toDouble())
    return Color(light, chroma * cos(angle).toFloat(), chroma * sin(angle).toFloat(), 1f, ColorSpaces.Oklab)
}

/** Helligkeit, Buntheit, Farbton. Umkehrung von [oklch]. */
fun Color.toOklch(): Triple<Float, Float, Float> {
    val (light, a, b) = convert(ColorSpaces.Oklab)
    return Triple(light, hypot(a, b), (Math.toDegrees(atan2(b, a).toDouble()).toFloat() + 360f) % 360f)
}

/** Nimmt so viel Buntheit weg, bis der Bildschirm die Farbe zeigen kann. Helligkeit und Farbton bleiben. */
fun Color.shown(): Color {
    val (light, chroma, hue) = toOklch()
    val fitting = generateSequence(chroma) { it * 0.95f }.take(60).map { oklch(light, it, hue).convert(ColorSpaces.ExtendedSrgb) }
        .firstOrNull { color -> listOf(color.red, color.green, color.blue).all { it in -0.002f..1.002f } }
    return (fitting ?: oklch(light, 0f, hue)).convert(ColorSpaces.Srgb)
}

/** Mischt zwei Farben. Fehlt eine, scheint dort das Papier durch. Fehlen beide, bleibt es farblos. */
fun blend(from: Color?, to: Color?, part: Float, paper: Color): Color? = when {
    part <= 0f -> from
    part >= 1f -> to
    from == null && to == null -> null
    else -> lerp((from ?: paper).convert(ColorSpaces.Oklab), (to ?: paper).convert(ColorSpaces.Oklab), part)
}

/** So steht [color] auf dem [paper]: im Dunkeln etwas satter und nie zu dunkel, mit Schrift von mindestens 4,5 zu 1. */
fun signal(color: Color, paper: Color, strength: SignalStrength): Signal {
    val dark = paper.luminance() < 0.5f
    var (light, chroma, hue) = color.toOklch()
    if (dark) {
        light -= 0.035f
        chroma *= 1.08f
    }
    if (strength == SignalStrength.STRONG) {
        light -= 0.03f
        chroma *= 1.35f
    }
    if (strength == SignalStrength.SOFT) {
        // Im Dunkeln weniger, sonst wären die dunkleren Farben kaum noch zu unterscheiden.
        val soft = lerp(oklch(light, chroma, hue), paper.convert(ColorSpaces.Oklab), if (dark) 0.35f else 0.55f).toOklch()
        light = soft.first
        chroma = soft.second
        hue = soft.third
    }
    light = if (dark) light.coerceAtLeast(0.42f) else light.coerceAtMost(0.95f)
    val shown = oklch(light, chroma, hue).shown()
    return Signal(shown, Inks.first { contrast(it, shown) >= READABLE })
}

/** Der Grund für den Zähler auf einer Karte. Er nimmt der Schrift nie ihre Lesbarkeit. */
fun badgeColor(container: Color, content: Color): Color {
    val tinted = content.copy(alpha = 0.12f).compositeOver(container)
    if (contrast(content, tinted) >= READABLE) return tinted
    return (if (content.luminance() > 0.5f) Color.Black else Color.White).copy(alpha = 0.2f).compositeOver(container)
}

internal const val READABLE = 4.5f

/** Eine davon ist auf jeder Farbe lesbar, das weiche Braunschwarz zuerst. */
private val Inks = listOf(Color(0xFF1C1210), Color.White, Color.Black)

internal fun contrast(a: Color, b: Color): Float {
    val (low, high) = listOf(a.luminance(), b.luminance()).sorted()
    return (high + 0.05f) / (low + 0.05f)
}
