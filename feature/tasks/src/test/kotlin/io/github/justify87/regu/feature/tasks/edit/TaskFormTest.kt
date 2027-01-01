package io.github.justify87.regu.feature.tasks.edit

import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.Task
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.time.DayOfWeek
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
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
    private val tuesday = friday.plusDays(4)
    private val week = ScheduleForm(friday)
    private val month = ScheduleForm(friday).withUnit(RepeatUnit.MONTH)
    private val year = ScheduleForm(friday).withUnit(RepeatUnit.YEAR)

    @Test
    fun `ohne Auswahl gilt jede Woche ab dem vorgeschlagenen Tag`() {
        assertEquals(Recurrence.ofDays(7, friday), week.rule())
        assertEquals(Recurrence.ofDays(7, tuesday), ScheduleForm(friday, first = tuesday).rule())
    }

    @Test
    fun `ein gewaehlter Tag beginnt beim naechsten ab heute, auch wenn eine andere Karte offen ist`() {
        val form = ScheduleForm(friday, first = tuesday).toggle(MONDAY)

        assertEquals(friday.plusDays(3), form.rule()!!.start)
        assertEquals("abgewaehlt gilt wieder der Vorschlag", tuesday, form.toggle(MONDAY).rule()!!.start)
    }

    @Test
    fun `selbst Gewaehltes bleibt beim Umentscheiden, auch kurz auf einer anderen Einheit`() {
        val third = NthWeekday(3, TUESDAY)
        val chosen = week.toggle(MONDAY).toggle(THURSDAY).withUnit(RepeatUnit.MONTH).withMonthWeekday(third)
        val back = chosen.withUnit(RepeatUnit.YEAR).withUnit(RepeatUnit.MONTH)

        assertEquals(third.ordinal, back.rule()!!.ordinal)
        assertEquals(setOf(MONDAY, THURSDAY), back.withUnit(RepeatUnit.WEEK).rule()!!.weekdays)
    }

    @Test
    fun `Monat kennt Anfang, Mitte und Ende, Jahr den Monat`() {
        assertEquals(LocalDate.of(2027, 1, 15), month.withMonthDay(15).rule()!!.start)
        assertEquals(LocalDate.of(2027, 1, 31), month.withMonthDay(31).rule()!!.start)
        assertEquals(emptySet<Int>(), month.withMonthDay(15).withMonthDay(15).monthDays)
        assertEquals(LocalDate.of(2027, 3, 1), year.withYearMonth(Month.MARCH).rule()!!.start)
        assertEquals("im laufenden Monat ab heute", friday, year.withYearMonth(Month.JANUARY).rule()!!.start)
        val first = year.withYearMonth(Month.MARCH).withYearByWeekday(true).rule()!!
        assertEquals("am 1. Montag im Maerz", listOf(1, setOf(MONDAY)), listOf(first.ordinal, first.weekdays))
    }

    @Test
    fun `zur Wahl stehen nur Tage, die passen, jede Woche einzeln auch bei groesserem Abstand`() {
        val sundays = week.toggle(SUNDAY).withEvery(2)
        val third = LocalDate.of(2027, 1, 3)

        assertEquals(listOf(third, third.plusDays(7), third.plusDays(14)), sundays.offeredStarts())
        assertEquals(third.plusDays(7), sundays.withStart(third.plusDays(7)).rule()!!.start)
        assertTrue(sundays.fits(third))
        assertFalse(sundays.fits(friday))
        assertEquals(listOf(friday, saturday, tuesday), ScheduleForm(friday, first = tuesday).offeredStarts())
        assertTrue("ohne Auswahl passt jeder Tag", week.fits(tuesday))
    }

    @Test
    fun `der Name bestimmt den Vorschlag, bis selbst etwas gewaehlt ist`() {
        val typed = TaskForm(week).named("Pflanzen gießen sonntags")
        assertEquals(setOf(SUNDAY), typed.schedule.weekdays)
        assertEquals("beim Tippen bleibt der Name", "Pflanzen gießen sonntags", typed.title)
        assertEquals("Pflanzen gießen", typed.settled().title)
        assertEquals("danach gilt es weiter", setOf(SUNDAY), typed.settled().named("Blumen").schedule.weekdays)
        assertEquals("wieder geloescht", week, typed.named("").schedule)
        assertEquals("sonntags", TaskForm(week).named("sonntags").settled().title)

        val own = TaskForm(week.toggle(MONDAY)).named("Bad sonntags").settled()
        assertEquals("Bad sonntags", own.title)
        assertEquals(setOf(MONDAY), own.schedule.weekdays)
    }

    @Test
    fun `abgeschaltet aendert der Name nichts am Rhythmus und bleibt, wie er ist`() {
        val blank = TaskForm.new(friday, friday, readNames = false)

        for (name in listOf("Pflanzen gießen sonntags", "Reifen wechseln", "Bad alle 2 Wochen")) {
            val typed = blank.named(name)
            assertEquals(blank.schedule, typed.schedule)
            assertEquals(name, typed.settled().title)
        }
        assertEquals(setOf(SUNDAY), TaskForm.new(friday, friday, readNames = true).named("Bad sonntags").schedule.weekdays)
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
        ScheduleForm(friday).withUnit(RepeatUnit.DAY).withEvery(10),
        week, week.toggle(MONDAY).toggle(THURSDAY).withEvery(2).toggle(Month.MARCH),
        month, month.toggleMonthDay(31), month.copy(byWeekday = true), year, year.withYearByWeekday(true),
        ScheduleForm(LocalDate.of(2028, 2, 29)).withUnit(RepeatUnit.YEAR),
        ScheduleForm(LocalDate.of(2027, 1, 29)).withUnit(RepeatUnit.YEAR).withYearByWeekday(true),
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
    fun `Montag bis Freitag aus der alten Seite wird zu fuenf Wochentagen mit denselben Terminen`() {
        val rule = Recurrence(friday, RepeatUnit.DAY, weekdays = DayOfWeek.entries.take(5).toSet())
        val edited = ScheduleForm.of(Task(1, "a", rule, lastDone = null, dueOn = friday), friday).rule()!!

        assertEquals(RepeatUnit.WEEK, edited.unit)
        assertEquals(rule.from(friday).take(10).toList(), edited.from(friday).take(10).toList())
        assertEquals(rule.averageDays, edited.averageDays)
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
    fun `alles laesst sich zwischenspeichern`() {
        for (schedule in forms) {
            val bytes = ByteArrayOutputStream().also { ObjectOutputStream(it).writeObject(TaskForm(schedule)) }
            assertEquals(TaskForm(schedule), ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).readObject())
        }
    }
}
