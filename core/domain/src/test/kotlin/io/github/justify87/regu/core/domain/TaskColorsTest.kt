package io.github.justify87.regu.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskColorsTest {
    private val yellow = Shade(0.89f, 0.15f, 91f)
    private val orange = Shade(0.8f, 0.15f, 62f)
    private val red = Shade(0.7f, 0.17f, 27f)
    private val warm = Gradient(null, listOf(Stop(0f, yellow), Stop(0.5f, orange), Stop(1f, red)))
    private val normal = TaskColors()

    private fun TaskColors.shade(every: Int, late: Long) = colorAt(lateness(Urgency(every + late, every)), warm)

    private fun only(shade: Shade?) = Blend(shade, shade, 0f)

    @Test
    fun `woechentlich beginnt Gelb am Termin, Orange gilt nach 2 und Rot nach 4 Tagen`() {
        assertEquals(yellow, normal.shade(7, 0).from)
        assertEquals(0f, normal.shade(7, 0).part)
        assertEquals(Blend(yellow, orange, 0.5f), normal.shade(7, 1))
        assertEquals(Blend(orange, red, 0f), normal.shade(7, 2))
        assertEquals(only(red), normal.shade(7, 4))
        assertEquals(only(red), normal.shade(7, 500))
    }

    @Test
    fun `alle 10 Tage ist 3 Tage nach dem Termin Orange und 6 Tage danach Rot`() {
        assertEquals(yellow, normal.shade(10, 2).from)
        assertEquals(orange, normal.shade(10, 3).from)
        assertEquals(orange, normal.shade(10, 5).from)
        assertEquals(only(red), normal.shade(10, 6))
    }

    @Test
    fun `eine jaehrliche Aufgabe laesst sich mehr Zeit, ausser es gelten feste Tage`() {
        assertEquals(yellow, normal.shade(365, 7).from)
        assertEquals(209, normal.lastAfterFor(365, warm))
        assertEquals(only(red), normal.copy(fixedDays = true).shade(365, 4))
        assertEquals(4, normal.copy(fixedDays = true).lastAfterFor(365, warm))
    }

    @Test
    fun `in Stufen gibt es keine Zwischentoene`() {
        assertEquals(only(yellow), normal.copy(inSteps = true).shade(7, 1))
    }

    @Test
    fun `Farben liegen immer an verschiedenen ganzen Tagen, auch bei wenig Platz`() {
        for (count in Gradient.STOPS) for (after in TaskColors.LAST_AFTER) for (at in listOf(0f, 0.5f, 1f)) {
            val stops = List(count) { Stop(if (it == 0) 0f else at, red) }
            val days = Gradient(null, stops).days(after)
            assertEquals("$count Farben, $after Tage: $days", days.distinct().sorted(), days)
            assertEquals(0, days.first())
            assertTrue(days.last() == after || after < count - 1)
        }
    }

    @Test
    fun `wer eine Vorlage aendert, bekommt eigene Farben`() {
        val changed = normal.edit(warm) { it.copy(upcoming = red) }

        assertEquals(Palette.OWN, changed.palette)
        assertEquals(warm.copy(upcoming = red), changed.own)
        // Danach zählt die eigene Fassung, nicht mehr die Vorlage.
        assertEquals(listOf(yellow), changed.edit(warm) { it.copy(stops = it.stops.take(1)) }.own?.stops?.map { it.shade })
        assertEquals(red, changed.edit(warm) { it.copy(stops = it.stops.take(1)) }.own?.upcoming)
    }

    @Test
    fun `eine Farbe laesst sich verschieben, aber nicht an ihren Nachbarn vorbei`() {
        fun moved(index: Int, day: Int) = normal.moveStop(warm, index, day).let { it.own!!.days(it.lastAfter) }

        assertEquals(listOf(0, 3, 4), moved(1, 3))
        assertEquals(listOf(0, 3, 4), moved(1, 9))
        assertEquals(listOf(0, 1, 4), moved(1, 0))
        assertEquals(listOf(0, 2, 10), moved(2, 10))
        assertEquals(listOf(0, 2, 56), moved(2, 99))
    }

    @Test
    fun `bis zu sechs Farben lassen sich einfuegen und wieder entfernen`() {
        var colors = normal
        repeat(3) { colors = colors.addStop(warm) }
        val days = colors.own!!.days(colors.lastAfter)

        assertEquals(6, colors.own!!.stops.size)
        assertEquals(listOf(0, 1, 2, 3, 4, 5), days)
        assertEquals(red, colors.own!!.stops.last().shade)

        repeat(4) { colors = colors.removeStop(warm, 1) }
        assertEquals(listOf(yellow, red), colors.own!!.stops.map { it.shade })
        assertEquals(listOf(0, 5), colors.own!!.days(colors.lastAfter))
    }

    @Test
    fun `eine neue Farbe liegt zwischen ihren Nachbarn, auch ueber den Anfang des Farbkreises hinweg`() {
        val pair = Gradient(null, listOf(Stop(0f, Shade(0.8f, 0.1f, 350f)), Stop(1f, Shade(0.6f, 0.2f, 30f))))
        val added = normal.addStop(pair).own!!.stops[normal.newStopIn(pair)]

        assertEquals(10f, added.shade!!.hue, 0.01f)
        assertEquals(0.7f, added.shade!!.light, 0.001f)
        assertEquals(0.5f, added.at)
    }

    @Test
    fun `das Tempo geht bis zwei Wochen tageweise, danach wochenweise`() {
        assertEquals(listOf(5, 14, 21, 21, 56), listOf(4, 13, 14, 15, 56).map(TaskColors::laterThan))
        assertEquals(listOf(2, 13, 14, 14, 49), listOf(2, 14, 15, 21, 56).map(TaskColors::earlierThan))
    }
}
