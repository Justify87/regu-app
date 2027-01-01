package io.github.justify87.regu.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.math.abs
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SignalTest {
    private val papers = listOf(Color(0xFFFAF8FF), Color(0xFF121318)) + listOf(false, true).flatMap { dark -> Tint.entries.map { it.scheme(dark).surface } }

    private fun assertReadable(color: Color) {
        for (paper in papers) for (strength in SignalStrength.entries) {
            val (shown, ink) = signal(color, paper, strength)
            val where = "${color.toOklch()} auf $paper, $strength"
            assertTrue("$where: Schrift nur ${contrast(shown, ink)} zu 1", contrast(shown, ink) >= 4.5f)
            assertTrue("$where: Zähler nur ${contrast(badgeColor(shown, ink), ink)} zu 1", contrast(badgeColor(shown, ink), ink) >= 4.5f)
        }
    }

    @Test
    fun `Schrift und Zaehler sind auf jeder einstellbaren Farbe gut lesbar`() {
        for (light in 0..100 step 4) for (chroma in 0..40 step 8) for (hue in 0 until 360 step 20) {
            assertReadable(oklch(light / 100f, chroma / 100f, hue.toFloat()))
        }
    }

    @Test
    fun `Schrift ist in jeder Vorlage auch auf den Zwischentoenen gut lesbar`() {
        val sets = with(SignalSets) { listOf(warm, traffic, sunset, blueOrange, oneTone(Color(0xFF475D92)), oneTone(Color(0xFF5E5E5E))) }
        for (set in sets) set.stops.zipWithNext { (_, from), (_, to) ->
            for (part in 0..10) assertReadable(blend(from, to, part / 10f, papers.first())!!)
        }
    }

    @Test
    fun `im Hellen sieht Warm aus wie bisher`() {
        for ((_, color) in SignalSets.warm.stops) assertClose(color, signal(color, papers[0], SignalStrength.MEDIUM).color)
    }

    @Test
    fun `im Dunkeln sieht Warm fast aus wie bisher`() {
        val before = listOf(Color(0xFFF7C63F), Color(0xFFFA9438), Color(0xFFF9695A))
        SignalSets.warm.stops.zip(before).forEach { (now, old) -> assertClose(old, signal(now.second, papers[1], SignalStrength.MEDIUM).color, 0.06f) }
    }

    @Test
    fun `auch zart und im Dunkeln bleiben die Farben jeder Vorlage unterscheidbar`() {
        val sets = with(SignalSets) { listOf(warm, traffic, sunset, blueOrange, oneTone(Color(0xFF475D92))) }
        for (set in sets) for (paper in papers.take(2)) for (strength in SignalStrength.entries) {
            set.stops.map { signal(it.second, paper, strength).color.convert(ColorSpaces.Oklab) }.zipWithNext { a, b ->
                val distance = hypot(hypot(a.red - b.red, a.green - b.green), a.blue - b.blue)
                assertTrue("$paper, $strength: $a und $b nur $distance auseinander", distance >= 0.04f)
            }
        }
    }

    @Test
    fun `ohne Farbe scheint das Papier durch`() {
        val yellow = SignalSets.warm.stops.first().second
        assertNull(blend(null, null, 0.5f, papers[0]))
        assertNull(blend(null, yellow, 0f, papers[0]))
        assertEquals(yellow, blend(null, yellow, 1f, papers[0]))
        assertTrue(blend(null, yellow, 0.5f, papers[0])!!.toOklch().second in 0.05f..0.1f)
    }

    @Test
    fun `hin und zurueck bleibt eine Farbe dieselbe`() {
        for (color in SignalSets.swatches) color.toOklch().let { (light, chroma, hue) -> assertClose(color, oklch(light, chroma, hue).shown()) }
    }

    private fun assertClose(a: Color, b: Color, by: Float = 0.012f) =
        assertTrue("$a und $b", abs(a.red - b.red) <= by && abs(a.green - b.green) <= by && abs(a.blue - b.blue) <= by)
}
