package io.github.justify87.regu.core.domain

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTest {
    private val friday = LocalDate.of(2027, 1, 1)
    private val nextFriday = friday.plusDays(7)
    private val weekly = Recurrence.ofDays(7, friday)

    private fun day(offset: Long) = friday.plusDays(offset)

    @Test
    fun `freitags faellig und am Sonntag erledigt heisst wieder Freitag`() {
        assertEquals(nextFriday, weekly.nextDue(friday, day(0)))
        assertEquals(nextFriday, weekly.nextDue(friday, day(2)))
        assertEquals(nextFriday, weekly.nextDue(friday, day(6)))
    }

    @Test
    fun `nach mehreren verpassten Wochen kommt der naechste Freitag, nicht gleich heute`() {
        assertEquals(day(14), weekly.nextDue(friday, day(7)))
        assertEquals(day(21), weekly.nextDue(friday, day(19)))
    }

    @Test
    fun `wer vorzieht, hat den Termin erledigt und bleibt im Takt`() {
        assertEquals(nextFriday, weekly.nextDue(friday, day(-1)))
        assertEquals(nextFriday, weekly.nextDue(friday, day(-6)))
    }

    @Test
    fun `der Wochentag bleibt immer gleich und der naechste Termin liegt nach der Erledigung`() {
        for (offset in -6L..60L) {
            val next = weekly.nextDue(friday, day(offset))!!
            assertEquals(DayOfWeek.FRIDAY, next.dayOfWeek)
            assertTrue(next > day(offset))
        }
    }

    @Test
    fun `ein nachgetragener Tag zaehlt nur, wenn er zum Termin gehoert`() {
        assertTrue(weekly.countsFor(friday, day(0)))
        assertTrue(weekly.countsFor(friday, day(2)))
        assertTrue(weekly.countsFor(friday, day(-2)))
        assertFalse(weekly.countsFor(friday, day(-6)))
        assertFalse(weekly.countsFor(friday, day(-30)))
        assertFalse(Recurrence.ofDays(1, friday).countsFor(friday, day(-1)))
    }

    @Test
    fun `nach dem letzten Termin gibt es keinen naechsten`() {
        val twice = weekly.copy(until = nextFriday)

        assertEquals(nextFriday, twice.nextDue(friday, friday))
        assertNull(twice.nextDue(nextFriday, day(9)))
        assertNull("auch wenn der letzte verpasst wurde", twice.nextDue(friday, day(9)))
    }
}
