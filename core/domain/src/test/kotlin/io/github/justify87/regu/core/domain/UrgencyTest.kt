package io.github.justify87.regu.core.domain

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class UrgencyTest {
    private val today = LocalDate.of(2026, 12, 31)

    private fun done(id: Long, intervalDays: Int, day: LocalDate) = day.plusDays(intervalDays.toLong()).let { due ->
        Task(id, "Aufgabe $id", Recurrence.ofDays(intervalDays, due), day, due)
    }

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
    fun `mit festen Tagen steht oben, was am laengsten ueberfaellig ist`() {
        val yearly = task(id = 1, intervalDays = 365, daysAgo = 372)
        val weekly = task(id = 2, intervalDays = 7, daysAgo = 11)

        assertEquals(listOf(yearly, weekly), listOf(weekly, yearly).rankedOn(today, fixedDays = true).map { it.task })
    }

    @Test
    fun `ueberfaellige Tage zaehlen ab dem Faelligkeitstag`() {
        assertEquals(-1, everyTenDays(9).overdueDays)
        assertEquals(0, everyTenDays(10).overdueDays)
        assertEquals(5, everyTenDays(15).overdueDays)
    }

    @Test
    fun `eine beendete Aufgabe ist nie dringend`() {
        assertEquals(-7, task(1, 7, 100).copy(dueOn = null).urgencyOn(today).overdueDays)
        assertEquals(0, task(1, 7, 100).copy(dueOn = null).missedOn(today))
    }
}
