package io.github.justify87.regu.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class TintTest {
    @Test
    fun `Schrift bleibt in jeder Farbe der App gut lesbar`() {
        for (tint in Tint.entries) for (dark in listOf(false, true)) with(tint.scheme(dark)) {
            val pairs = mapOf(
                "Knopf" to (primary to onPrimary),
                "Kopf" to (primaryContainer to onPrimaryContainer),
                "Seite" to (surface to onSurface),
                "Seite, blass" to (surface to onSurfaceVariant),
                "Gruppe" to (surfaceContainer to onSurface),
                "Gruppe, blass" to (surfaceContainer to onSurfaceVariant),
                "Knopf in der Gruppe" to (secondaryContainer to onSecondaryContainer),
                "Hinweis" to (inverseSurface to inverseOnSurface),
            )
            pairs.forEach { (name, pair) ->
                val contrast = contrast(pair.first, pair.second)
                assertTrue("$tint, dunkel=$dark, $name: nur $contrast zu 1", contrast >= 4.5f)
            }
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val (low, high) = listOf(a.luminance(), b.luminance()).sorted()
        return (high + 0.05f) / (low + 0.05f)
    }
}
