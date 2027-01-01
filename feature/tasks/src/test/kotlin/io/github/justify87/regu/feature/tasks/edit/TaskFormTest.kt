package io.github.justify87.regu.feature.tasks.edit

import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.Task
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalDate
import java.time.Month
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskFormTest {
    private val friday = LocalDate.of(2027, 1, 1)
    private val saturday = friday.plusDays(1)
    private val week = ScheduleForm(friday).withUnit(RepeatUnit.WEEK)
    private val month = ScheduleForm(friday).withUnit(RepeatUnit.MONTH)
    private val year = ScheduleForm(friday).withUnit(RepeatUnit.YEAR)

    @Test
    fun `nur Weiter ergibt jede Woche ab dem vorgeschlagenen Tag`() {
        val form = generateSequence(TaskForm(ScheduleForm(friday), title = "Bad")) { it.advance() }.elementAt(4)

        assertEquals(Step.DETAILS, form.step)
        assertEquals(Recurrence.ofDays(7, friday), form.schedule.rule())
        assertEquals(form, form.advance())
    }

    @Test
    fun `der erste Tipp ersetzt den Vorschlag, weitere kommen dazu, einer bleibt immer`() {
        assertEquals(setOf(MONDAY), week.toggle(MONDAY).weekdays)
        assertEquals(setOf(MONDAY, THURSDAY), week.toggle(MONDAY).toggle(THURSDAY).weekdays)
        assertEquals(setOf(MONDAY), week.toggle(MONDAY).toggle(MONDAY).weekdays)
        assertEquals(setOf(15), month.toggleMonthDay(15).monthDays)
        assertEquals("auch nach einem Tipp bei der Woche", setOf(15), week.toggle(MONDAY).withUnit(RepeatUnit.MONTH).toggleMonthDay(15).monthDays)
    }

    @Test
    fun `der Vorschlag folgt dem Datum, selbst Gewaehltes bleibt`() {
        assertEquals(setOf(SATURDAY), week.withStart(saturday).weekdays)
        assertEquals(setOf(MONDAY, THURSDAY), week.toggle(MONDAY).toggle(THURSDAY).withStart(saturday).weekdays)
        assertEquals(setOf(2), month.withStart(saturday).monthDays)
        val third = NthWeekday(3, TUESDAY)
        val chosen = month.copy(byWeekday = true, monthWeekday = third)
        assertEquals(third, chosen.withStart(saturday).monthWeekday)
        assertEquals("kurz auf Jahr und zurueck", third, chosen.withUnit(RepeatUnit.YEAR).withUnit(RepeatUnit.MONTH).monthWeekday)
    }

    @Test
    fun `das Ende nach Anzahl und am Datum`() {
        val twice = week.copy(end = End.COUNT, count = 2).rule()!!
        assertEquals(friday.plusDays(7), twice.until)
        assertTrue(twice.counted)
        assertEquals(friday.plusDays(8), week.copy(end = End.DATE, until = friday.plusDays(8)).rule()!!.until)
        assertNull("Ende vor dem ersten Montag", week.toggle(MONDAY).copy(end = End.DATE, until = saturday).rule())
    }

    @Test
    fun `alle zwoelf Monate sind keine Einschraenkung`() {
        val eleven = Month.entries.drop(1).fold(week) { form, month -> form.toggle(month) }

        assertEquals(11, eleven.months.size)
        assertEquals(emptySet<Month>(), eleven.toggle(Month.JANUARY).months)
    }

    private val forms = listOf(
        ScheduleForm(friday).withUnit(RepeatUnit.DAY).withEvery(10), ScheduleForm(friday).withUnit(RepeatUnit.DAY).copy(workdays = true),
        week, week.toggle(MONDAY).toggle(THURSDAY).withEvery(2).toggle(Month.MARCH),
        month, month.toggleMonthDay(31), month.copy(byWeekday = true), year, year.copy(byWeekday = true),
        ScheduleForm(LocalDate.of(2028, 2, 29)).withUnit(RepeatUnit.YEAR),
        ScheduleForm(LocalDate.of(2027, 1, 29)).withUnit(RepeatUnit.YEAR).copy(byWeekday = true),
        week.copy(end = End.COUNT, count = 5), week.copy(end = End.DATE),
    )

    @Test
    fun `eine gespeicherte Regel kommt beim Bearbeiten unveraendert wieder heraus`() {
        for (form in forms) {
            val rule = form.rule()!!
            val task = Task(1, "a", rule, lastDone = null, dueOn = rule.start)
            assertEquals(rule, ScheduleForm.of(task, friday).rule())

            // Auch spaeter, wenn schon Termine vorbei sind: gleiche Termine wie bisher.
            val later = rule.next(rule.start)!!
            val edited = ScheduleForm.of(task.copy(dueOn = later), friday).rule()!!
            assertEquals(rule.from(later).take(10).toList(), edited.from(later).take(10).toList())
        }
    }

    @Test
    fun `Beendetes laesst sich oeffnen und neu starten`() {
        val rule = week.copy(end = End.COUNT, count = 3).rule()!!
        val form = ScheduleForm.of(Task(1, "a", rule, friday, dueOn = null), today = friday.plusDays(100))

        assertEquals(3, form.count)
        assertEquals("wieder ein Freitag", friday.plusDays(105), form.withStart(friday.plusDays(101)).rule()!!.start)
    }

    @Test
    fun `der Termin wird nur aufgefrischt, wenn ihn niemand angefasst hat`() {
        val before = TaskForm(week, title = "alt")
        val now = TaskForm(week.withStart(saturday), title = "alt")

        assertEquals(now.copy(title = "neu"), before.copy(title = "neu").refreshed(before, now))
        val touched = before.copy(schedule = month)
        assertEquals(touched, touched.refreshed(before, now))
    }

    @Test
    fun `Weitergehen allein ist keine Aenderung, und alles laesst sich zwischenspeichern`() {
        val form = TaskForm(ScheduleForm(friday))
        assertFalse(form.advance().differsFrom(form))
        assertTrue(form.copy(note = "x").differsFrom(form))

        for (schedule in forms) {
            val bytes = ByteArrayOutputStream().also { ObjectOutputStream(it).writeObject(TaskForm(schedule)) }
            assertEquals(TaskForm(schedule), ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).readObject())
        }
        assertEquals(setOf(FRIDAY), week.weekdays)
    }
}
