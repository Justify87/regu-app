package io.github.justify87.regu.core.domain

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrgencyTest {
    private val today = LocalDate.of(2026, 12, 31)

    private fun done(id: Long, intervalDays: Int, day: LocalDate) = Task(id, "Aufgabe $id", intervalDays, day, day.plusDays(intervalDays.toLong()))

    private fun task(id: Long, intervalDays: Int, daysAgo: Long) =
        done(id, intervalDays, today.minusDays(daysAgo))

    private fun everyTenDays(daysAgo: Long) = task(1, 10, daysAgo).urgencyOn(today)

    @Test
    fun `woechentlich 4 Tage zu spaet steht ueber jaehrlich 1 Woche zu spaet`() {
        val yearly = task(id = 1, intervalDays = 365, daysAgo = 372)
        val weekly = task(id = 2, intervalDays = 7, daysAgo = 11)

        val ranked = listOf(yearly, weekly).rankedOn(today)

        assertEquals(listOf(weekly, yearly), ranked.map { it.task })
        assertEquals(1.57, ranked[0].urgency.ratio, 0.005)
        assertEquals(1.02, ranked[1].urgency.ratio, 0.005)
    }

    @Test
    fun `alle 10 Tage ist Tag 9 neutral, Tag 10 gelb, Tag 13 orange und Tag 15 rot`() {
        assertEquals(UrgencyLevel.NEUTRAL, everyTenDays(9).level)
        assertEquals(UrgencyLevel.YELLOW, everyTenDays(10).level)
        assertEquals(UrgencyLevel.YELLOW, everyTenDays(12).level)
        assertEquals(UrgencyLevel.ORANGE, everyTenDays(13).level)
        assertEquals(UrgencyLevel.RED, everyTenDays(15).level)
        assertEquals(UrgencyLevel.RED, everyTenDays(500).level)
    }

    @Test
    fun `die Farbe fliesst zwischen den Stufen und springt nicht zurueck`() {
        assertEquals(0f, everyTenDays(9).heat)
        assertEquals(1f, everyTenDays(10).heat)
        assertEquals(1.4f, everyTenDays(11).heat, 0.001f)
        assertEquals(2.2f, everyTenDays(13).heat, 0.001f)
        assertEquals(3f, everyTenDays(15).heat)
        assertEquals(3f, everyTenDays(500).heat)
        val heats = (0L..30L).map { everyTenDays(it).heat }
        assertEquals(heats.sorted(), heats)
    }

    @Test
    fun `die Zeitumstellung veraendert die Tageszahl nicht`() {
        val berlin = ZoneId.of("Europe/Berlin")
        // Kurz vor Mitternacht bis kurz nach Mitternacht: im Maerz fehlt dazwischen eine Stunde.
        val beforeSpring = ZonedDateTime.of(2026, 3, 28, 23, 50, 0, 0, berlin).toLocalDate()
        val afterSpring = ZonedDateTime.of(2026, 3, 30, 0, 10, 0, 0, berlin).toLocalDate()
        val beforeAutumn = ZonedDateTime.of(2026, 10, 24, 0, 10, 0, 0, berlin).toLocalDate()
        val afterAutumn = ZonedDateTime.of(2026, 10, 25, 23, 50, 0, 0, berlin).toLocalDate()

        assertEquals(2, done(1, 7, beforeSpring).urgencyOn(afterSpring).elapsedDays)
        assertEquals(1, done(1, 7, beforeAutumn).urgencyOn(afterAutumn).elapsedDays)
    }

    @Test
    fun `nach einer Reise ueber die Datumsgrenze gibt es keine negativen Tage`() {
        val doneInTokyo = today.plusDays(1)

        assertEquals(0, done(1, 7, doneInTokyo).urgencyOn(today).elapsedDays)
    }

    @Test
    fun `bei gleicher Dringlichkeit bleibt die Reihenfolge fest`() {
        val tasks = listOf(task(2, 10, 5), task(1, 10, 5))

        assertEquals(listOf(1L, 2L), tasks.rankedOn(today).map { it.task.id })
    }

    @Test
    fun `ueberfaellige Tage zaehlen ab dem Faelligkeitstag`() {
        assertEquals(-1, everyTenDays(9).overdueDays)
        assertEquals(0, everyTenDays(10).overdueDays)
        assertEquals(5, everyTenDays(15).overdueDays)
    }

    @Test
    fun `der Rhythmus wird in der groessten glatten Einheit gezeigt`() {
        assertEquals(Interval(10, IntervalUnit.DAYS), Interval.ofDays(10))
        assertEquals(Interval(2, IntervalUnit.WEEKS), Interval.ofDays(14))
        assertEquals(Interval(3, IntervalUnit.MONTHS), Interval.ofDays(90))
        assertTrue((1..400).all { Interval.ofDays(it).days == it })
    }
}
