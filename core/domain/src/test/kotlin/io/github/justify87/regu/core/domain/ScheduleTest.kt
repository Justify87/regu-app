package io.github.justify87.regu.core.domain

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTest {
    private val friday = LocalDate.of(2027, 1, 1)
    private val nextFriday = friday.plusDays(7)

    private fun day(offset: Long) = friday.plusDays(offset)

    @Test
    fun `freitags faellig und am Sonntag erledigt heisst wieder Freitag`() {
        assertEquals(nextFriday, nextDue(friday, 7, day(0)))
        assertEquals(nextFriday, nextDue(friday, 7, day(2)))
        assertEquals(nextFriday, nextDue(friday, 7, day(6)))
    }

    @Test
    fun `nach mehreren verpassten Wochen kommt der naechste Freitag, nicht gleich heute`() {
        assertEquals(day(14), nextDue(friday, 7, day(7)))
        assertEquals(day(21), nextDue(friday, 7, day(19)))
    }

    @Test
    fun `wer vorzieht, hat den Termin erledigt und bleibt im Takt`() {
        assertEquals(nextFriday, nextDue(friday, 7, day(-1)))
        assertEquals(nextFriday, nextDue(friday, 7, day(-6)))
    }

    @Test
    fun `der Wochentag bleibt immer gleich und der naechste Termin liegt nach der Erledigung`() {
        for (offset in -6L..60L) {
            val next = nextDue(friday, 7, day(offset))
            assertEquals(DayOfWeek.FRIDAY, next.dayOfWeek)
            assertTrue(next > day(offset))
        }
    }

    @Test
    fun `ein nachgetragener Tag zaehlt nur, wenn er zum Termin gehoert`() {
        assertTrue(countsFor(friday, 7, day(0)))
        assertTrue(countsFor(friday, 7, day(2)))
        assertTrue(countsFor(friday, 7, day(-2)))
        assertFalse(countsFor(friday, 7, day(-6)))
        assertFalse(countsFor(friday, 7, day(-30)))
        assertFalse(countsFor(friday, 1, day(-1)))
    }

    @Test
    fun `ein neuer Rhythmus rechnet ab dem vorigen Termin`() {
        val done = Task(1, "a", 7, lastDone = friday, dueOn = nextFriday)

        assertEquals(nextFriday, done.dueWithInterval(7, friday))
        assertEquals(day(3), done.dueWithInterval(3, friday))
        assertEquals(day(14), done.dueWithInterval(14, friday))
        assertEquals("nie in der Vergangenheit", day(5), done.dueWithInterval(3, day(5)))
        assertEquals("Ueberfaelliges bleibt", nextFriday, done.dueWithInterval(30, day(9)))
        assertEquals("nie erledigt", nextFriday, done.copy(lastDone = null).dueWithInterval(3, friday))
    }
}
