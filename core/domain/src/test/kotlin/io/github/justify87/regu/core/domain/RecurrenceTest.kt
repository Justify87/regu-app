package io.github.justify87.regu.core.domain

import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalDate
import java.time.Month
import java.time.Month.APRIL
import java.time.Month.FEBRUARY
import java.time.Month.JANUARY
import java.time.Month.MARCH
import java.time.Month.SEPTEMBER
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurrenceTest {
    private val friday = LocalDate.of(2027, 1, 1)
    private val summer = Month.entries.filter { it in MARCH..SEPTEMBER }.toSet()

    private fun date(year: Int, month: Int, day: Int) = LocalDate.of(year, month, day)

    /** Die ersten Termine in kurzer Schreibweise: "1.1.27 8.1.27". */
    private fun Recurrence.dates(count: Int = 3) = anchored().let { it.from(it.start) }.take(count)
        .joinToString(" ") { "${it.dayOfMonth}.${it.monthValue}.${it.year % 100}" }

    private fun daily(start: LocalDate = friday, every: Int = 1) = Recurrence(start, RepeatUnit.DAY, every)

    private fun weekly(start: LocalDate = friday, every: Int = 1, vararg days: DayOfWeek) =
        Recurrence(start, RepeatUnit.WEEK, every, days.toSet().ifEmpty { setOf(start.dayOfWeek) })

    private fun monthly(start: LocalDate, every: Int = 1, vararg days: Int) =
        Recurrence(start, RepeatUnit.MONTH, every, monthDays = days.toSet().ifEmpty { setOf(start.dayOfMonth) })

    private fun monthlyByWeekday(start: LocalDate, every: Int = 1) = Recurrence(
        start, RepeatUnit.MONTH, every, setOf(start.dayOfWeek), ordinal = start.ordinalInMonth,
    )

    private fun yearly(start: LocalDate) =
        Recurrence(start, RepeatUnit.YEAR, monthDays = setOf(start.dayOfMonth), months = setOf(start.month))

    @Test
    fun `Tage zaehlen ab dem Beginn, werktags faellt das Wochenende weg`() {
        assertEquals("1.1.27 11.1.27 21.1.27", daily(every = 10).dates())
        assertEquals("1.1.27 4.1.27 5.1.27", daily().copy(weekdays = (MONDAY..FRIDAY).days()).dates())
    }

    @Test
    fun `mehrere Wochentage und alle zwei Wochen`() {
        assertEquals("4.1.27 7.1.27 18.1.27", weekly(friday, 2, MONDAY, THURSDAY).dates())
        assertEquals("1.1.27 15.1.27 29.1.27", weekly(every = 2).dates())
    }

    @Test
    fun `der 31 wird zum Monatsletzten, mehrere Monatstage gehen auch`() {
        assertEquals("31.1.27 28.2.27 31.3.27", monthly(date(2027, 1, 31)).dates())
        assertEquals("15.1.27 1.2.27 15.2.27", monthly(date(2027, 1, 10), 1, 1, 15).dates())
        assertEquals("im Februar nur einmal", "28.2.27 29.3.27 30.3.27", monthly(date(2027, 2, 1), 1, 29, 30).dates())
    }

    @Test
    fun `der zweite Donnerstag und der letzte Freitag im Monat`() {
        assertEquals("14.1.27 11.2.27 11.3.27", monthlyByWeekday(date(2027, 1, 14)).dates())
        assertEquals("29.1.27 26.2.27 26.3.27", monthlyByWeekday(date(2027, 1, 29)).dates())
        assertEquals("14.1.27 8.4.27 8.7.27", monthlyByWeekday(date(2027, 1, 14), every = 3).dates())
    }

    @Test
    fun `jaehrlich am Datum, auch am 29 Februar, oder am Wochentag`() {
        assertEquals("29.2.28 28.2.29 28.2.30 28.2.31 29.2.32", yearly(date(2028, 2, 29)).dates(5))
        val second = date(2027, 1, 14)
        val thursday = Recurrence(second, RepeatUnit.YEAR, 1, setOf(THURSDAY), ordinal = 2, months = setOf(JANUARY))
        assertEquals("14.1.27 13.1.28 11.1.29", thursday.dates())
    }

    @Test
    fun `nur in bestimmten Monaten, der Abstand laeuft ueber die Winterpause weiter`() {
        assertEquals("2.4.27 9.4.27 16.4.27", weekly().copy(months = Month.entries.filter { it >= APRIL }.toSet()).dates())
        assertEquals("22.10.27 7.4.28 21.4.28", weekly(date(2027, 10, 22), 2).copy(months = summer + Month.OCTOBER - MARCH).dates())
        assertEquals("1.2.27 2.2.27", daily().copy(months = setOf(FEBRUARY)).dates(2))
    }

    @Test
    fun `nach dem Ende kommt kein Termin mehr`() {
        val rule = weekly().copy(until = date(2027, 1, 8))

        assertEquals("1.1.27 8.1.27", rule.dates())
        assertNull(rule.next(date(2027, 1, 8)))
    }

    @Test
    fun `der Beginn rueckt auf den ersten passenden Tag`() {
        assertEquals(date(2027, 1, 4), weekly(friday, 2, MONDAY).anchored().start)
        assertEquals(friday, weekly().anchored().start)
    }

    private val many = listOf(
        daily(every = 10), daily().copy(weekdays = (MONDAY..FRIDAY).days()), daily().copy(months = summer),
        weekly(friday, 2, MONDAY, THURSDAY), weekly(every = 3).copy(months = summer),
        monthly(date(2027, 1, 31)), monthly(friday, 2, 1, 15, 31), monthlyByWeekday(date(2027, 1, 29), 3),
        yearly(date(2028, 2, 29)), weekly().copy(until = date(2028, 1, 1)),
    ).map { it.anchored() }

    @Test
    fun `neu verankert an einem spaeteren Termin bleibt der Takt derselbe`() {
        for (rule in many) for (later in rule.from(rule.start).take(8)) {
            val moved = rule.copy(start = later)
            assertEquals(rule.from(later).take(20).toList(), moved.from(later).take(20).toList())
            assertEquals(moved, moved.anchored())
        }
    }

    @Test
    fun `vor und zurueck passen zusammen und jeder Termin wird erkannt`() {
        for (rule in many) {
            val dates = rule.from(rule.start).take(12).toList()
            assertEquals(dates.dropLast(1), dates.drop(1).map { rule.previous(it) })
            val between = generateSequence(rule.start) { it.plusDays(1) }.takeWhile { it <= dates.last() }
            assertEquals(dates, between.filter(rule::isOn).toList())
        }
        assertEquals("auch vor dem Beginn", date(2026, 12, 25), weekly().previous(friday))
    }

    @Test
    fun `alte Angaben in Tagen werden zu Wochen und Monaten und behalten den Termin`() {
        val due = date(2027, 1, 12)

        assertEquals(weekly(due, 2), Recurrence.ofDays(14, due))
        assertEquals(monthly(due, 3), Recurrence.ofDays(90, due))
        assertEquals(daily(due, 10), Recurrence.ofDays(10, due))
        for (days in 1..400) {
            val rule = Recurrence.ofDays(days, due)
            assertEquals(days, rule.averageDays)
            assertTrue(rule.isOn(due))
            assertEquals(rule, rule.anchored())
        }
    }

    @Test
    fun `der uebliche Abstand richtet sich nach der Zahl der Tage`() {
        assertEquals(3, weekly(friday, 1, MONDAY, THURSDAY).averageDays)
        assertEquals(1, weekly(friday, 1, *DayOfWeek.entries.toTypedArray()).averageDays)
        assertEquals(15, monthly(friday, 1, 1, 15).averageDays)
        assertEquals(365, yearly(friday).averageDays)
    }

    @Test
    fun `unsinnige Regeln werden abgelehnt`() {
        listOf<() -> Recurrence>(
            { daily(every = 0) },
            { Recurrence(friday, RepeatUnit.WEEK) },
            { Recurrence(friday, RepeatUnit.MONTH) },
            { monthly(friday, 1, 32) },
            { Recurrence(friday, RepeatUnit.MONTH, weekdays = setOf(MONDAY, TUESDAY), ordinal = 1) },
            { Recurrence(friday, RepeatUnit.YEAR, monthDays = setOf(1)) },
            { weekly().copy(until = friday.minusDays(1)) },
        ).forEach { assertThrows(IllegalArgumentException::class.java) { it() } }
    }

    private fun ClosedRange<DayOfWeek>.days() = DayOfWeek.entries.filter { it in this }.toSet()
}
