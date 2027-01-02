package io.github.justify87.regu.core.domain

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Zwei Wochen Pause von Dienstag, 5. Januar, bis Montag, 18. Januar. Am Dienstag, 19. Januar, geht es weiter. */
class PauseTest {
    private val begin = LocalDate.of(2027, 1, 5)
    private val resume = LocalDate.of(2027, 1, 19)
    private val pauses = listOf(Pause(begin, resume))

    private val daily = task("täglich", Recurrence(january(5), RepeatUnit.DAY))
    private val weekly = task("donnerstags", Recurrence(january(7), RepeatUnit.WEEK, weekdays = setOf(DayOfWeek.THURSDAY)))
    private val biweekly = task("alle zwei Wochen", Recurrence(january(7), RepeatUnit.WEEK, every = 2, weekdays = setOf(DayOfWeek.THURSDAY)))
    private val monthly = task("monatlich", Recurrence(january(15), RepeatUnit.MONTH, monthDays = setOf(15)))

    /** Seit Freitag, 1. Januar, offen. Beim Beginn der Pause also schon drei volle Tage zu spät. */
    private val late = task("vorher überfällig", Recurrence(january(1), RepeatUnit.WEEK, weekdays = setOf(DayOfWeek.FRIDAY)))
    private val all = listOf(daily, weekly, biweekly, monthly, late)

    private fun january(day: Int) = LocalDate.of(2027, 1, day)

    private fun task(title: String, rule: Recurrence) = Task(title.hashCode().toLong(), title, rule, lastDone = null, dueOn = rule.start)

    private fun List<Task>.on(day: LocalDate, fixedDays: Boolean = false) =
        planFrom(day, daysAhead = 5, fixedDays = fixedDays, pauses = pauses)

    private fun Task.dueOnceOver(today: LocalDate = resume) = afterPauses(pauses, today).dueOn

    @Test
    fun `nach der Pause ist nichts zusaetzlich ueberfaellig, mit beiden Rechenarten`() {
        for (fixedDays in listOf(false, true)) {
            val now = all.on(resume, fixedDays).first().tasks
            val colors = TaskColors(fixedDays = fixedDays)

            assertEquals(listOf("vorher überfällig"), now.filter { it.missed > 0 }.map { it.task.title })
            assertEquals(listOf("vorher überfällig"), now.filter { colors.lateness(it.urgency!!) > 0 }.map { it.task.title })
            assertEquals("vorher überfällig", now.first().task.title)
            assertEquals(setOf("täglich", "alle zwei Wochen", "monatlich", "vorher überfällig"), now.map { it.task.title }.toSet())
        }
    }

    @Test
    fun `woechentlich und oefter geht im festen Takt weiter, Selteneres ist am ersten Tag dran`() {
        assertEquals(resume, daily.dueOnceOver())
        assertEquals(january(21), weekly.dueOnceOver())
        assertEquals(resume, biweekly.dueOnceOver())
        assertEquals(resume, monthly.dueOnceOver())
        assertEquals(january(1), late.dueOnceOver())
        assertEquals(listOf("donnerstags"), all.on(resume)[2].tasks.filter { it.mark == Mark.OPEN }.map { it.task.title })
    }

    @Test
    fun `vorher Ueberfaelliges wird in der Pause nicht schlimmer und zaehlt danach weiter`() {
        val days = listOf(january(4), begin, january(12), january(18), resume, january(20)).map { late.urgencyOn(it, pauses).overdueDays }
        assertEquals(listOf(3L, 3L, 3L, 3L, 4L, 5L), days)
        // Verpasst sind der 1. und danach erst wieder der 22. Januar, nicht der 8. und 15.
        assertEquals(listOf(1, 1, 2), listOf(resume, january(21), january(22)).map { late.missedOn(it, pauses) })
    }

    @Test
    fun `nach der Pause wird alles wieder ganz normal ueberfaellig`() {
        val later = all.on(january(23)).first().tasks.associateBy { it.task.title }

        assertEquals(listOf(4L, 2L, 4L), listOf("täglich", "donnerstags", "monatlich").map { later.getValue(it).urgency!!.overdueDays })
        assertEquals(listOf(5, 1, 1), listOf("täglich", "donnerstags", "monatlich").map { later.getValue(it).missed })
    }

    @Test
    fun `waehrend der Pause bleibt alles sichtbar, ohne Zaehler und als Pause gekennzeichnet`() {
        val plan = all.on(january(16))

        assertEquals(all.map { it.title }.toSet(), plan.first().tasks.map { it.task.title }.toSet())
        assertTrue(plan.flatMap { it.tasks }.all { it.paused && it.missed == 0 })
        assertTrue(all.on(january(4)).flatMap { it.tasks }.none { it.paused })
        assertTrue(all.on(resume).flatMap { it.tasks }.none { it.paused })
    }

    @Test
    fun `eine geplante Pause aendert vorher nichts`() {
        assertEquals(all.planFrom(january(4), 5), all.on(january(4)))
    }

    @Test
    fun `zwei Pausen direkt nacheinander wirken wie eine`() {
        val two = listOf(Pause(january(12), resume), Pause(begin, january(12)))

        assertEquals(all.map { it.dueOnceOver() }, all.map { it.afterPauses(two, resume).dueOn })
        assertEquals(4, late.urgencyOn(resume, two).overdueDays)
    }

    @Test
    fun `endet die Wiederholung in der Pause, bleibt der letzte Termin offen`() {
        assertEquals(resume, weekly.copy(rule = weekly.rule.copy(until = january(14))).dueOnceOver())
        assertNull(weekly.copy(dueOn = null).dueOnceOver())
    }

    @Test
    fun `frueher beenden merkt sich nur die vergangenen Tage, absagen gar nichts`() {
        val running = UserSettings(pauses = pauses)

        assertEquals(listOf(Pause(begin, january(10))), running.withPause(null, january(10)).pauses)
        assertEquals(emptyList<Pause>(), running.withPause(null, begin).pauses)
        assertEquals(emptyList<Pause>(), running.withPause(null, january(2)).pauses)
    }

    @Test
    fun `eine neue Pause ersetzt nur die offene`() {
        val longer = Pause(begin, january(26))
        val next = Pause(january(25), january(30))

        assertEquals(listOf(longer), UserSettings(pauses = pauses).withPause(longer, january(10)).pauses)
        assertEquals(pauses + next, UserSettings(pauses = pauses).withPause(next, resume).pauses)
        assertEquals(next, UserSettings(pauses = pauses + next).openPause(resume))
        assertNull(UserSettings(pauses = pauses).openPause(resume))
    }
}
