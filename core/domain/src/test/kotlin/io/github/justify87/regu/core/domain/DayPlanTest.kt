package io.github.justify87.regu.core.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DayPlanTest {
    private val friday = LocalDate.of(2027, 1, 1)

    private fun new(title: String, every: Int, dueIn: Long) =
        Task(title.hashCode().toLong(), title, every, lastDone = null, dueOn = friday.plusDays(dueIn))

    private fun done(title: String, every: Int, daysAgo: Long) =
        Task(title.hashCode().toLong(), title, every, friday.minusDays(daysAgo), dueOn = friday.plusDays(every - daysAgo))

    private fun List<PlannedDay>.titles() = map { day -> day.tasks.map { it.task.title } }

    private fun Task.missedOn(daysLater: Long) = urgencyOn(friday.plusDays(daysLater)).missedCount

    @Test
    fun `es gibt heute, die naechsten Tage und spaeter`() {
        val plan = emptyList<Task>().planFrom(friday, daysAhead = 5)

        assertEquals((0L..5L).map(friday::plusDays) + null, plan.map { it.day })
    }

    @Test
    fun `jede Aufgabe steht an ihrem Tag, Ueberfaelliges rueckt auf heute`() {
        val tasks = listOf(
            new("heute", 30, dueIn = 0), new("lange her", 30, dueIn = -20), new("morgen", 30, dueIn = 1),
            new("letzter Tag", 30, dueIn = 2), new("danach", 30, dueIn = 9), new("knapp danach", 30, dueIn = 3),
        )

        assertEquals(
            listOf(listOf("lange her", "heute"), listOf("morgen"), listOf("letzter Tag"), listOf("knapp danach", "danach")),
            tasks.planFrom(friday, daysAhead = 2).titles(),
        )
    }

    @Test
    fun `keine Aufgabe geht verloren, egal wie viele Tage zu sehen sind`() {
        val tasks = (-40L..40L).map { new("n$it", 7, dueIn = it) } + (0L..40L).map { done("d$it", 10, daysAgo = it) }

        for (days in Settings.DAYS_AHEAD) {
            val shown = tasks.planFrom(friday, days).flatMap { it.tasks }.map { it.task }.toSet()
            assertEquals(tasks.toSet(), shown)
        }
    }

    @Test
    fun `taegliche und zweitaegige Aufgaben stehen an jedem ihrer Tage`() {
        val plan = listOf(new("taeglich", 1, dueIn = -3), new("jeden zweiten", 2, dueIn = 1)).planFrom(friday, 4)

        assertEquals(List(5) { true } + false, plan.map { day -> day.tasks.any { it.task.title == "taeglich" } })
        assertEquals(
            listOf(false, true, false, true, false, false),
            plan.map { day -> day.tasks.any { it.task.title == "jeden zweiten" } },
        )
        // Abhaken geht nur beim naechsten Termin, der Rest ist Ausblick.
        assertEquals(
            listOf(Mark.OPEN, Mark.PREVIEW),
            listOf(plan[1], plan[3]).map { day -> day.tasks.single { it.task.title == "jeden zweiten" }.mark },
        )
    }

    @Test
    fun `heute Erledigtes bleibt heute unten stehen und ist sonst nur Ausblick`() {
        val plan = listOf(done("erledigt", 3, daysAgo = 0), new("offen", 7, dueIn = 0)).planFrom(friday, 5)

        assertEquals(listOf("offen", "erledigt"), plan[0].tasks.map { it.task.title })
        assertEquals(listOf(Mark.OPEN, Mark.DONE), plan[0].tasks.map { it.mark })
        assertEquals(Mark.PREVIEW, plan[3].tasks.single().mark)
    }

    @Test
    fun `der Zaehler steigt mit jedem weiteren Termin`() {
        val weekly = new("wöchentlich", 7, dueIn = 0)

        assertEquals(listOf(0, 1, 1, 2, 2, 3), listOf(0L, 1, 6, 7, 13, 14).map { weekly.missedOn(it) })
        assertEquals(0, done("erledigt", 7, daysAgo = 0).missedOn(7))
        assertEquals(2, done("erledigt", 7, daysAgo = 0).missedOn(14))
    }

    @Test
    fun `eine noch nie erledigte Aufgabe wird ab ihrem ersten Termin dringend`() {
        val task = new("neu", 10, dueIn = 0)

        assertEquals(UrgencyLevel.YELLOW, task.urgencyOn(friday).level)
        assertEquals(UrgencyLevel.RED, task.urgencyOn(friday.plusDays(5)).level)
        assertEquals(UrgencyLevel.NEUTRAL, new("fern", 7, dueIn = 300).urgencyOn(friday).level)
    }

    @Test
    fun `ueberfaellige Aufgaben stehen auch an ihrem naechsten festen Termin`() {
        // Mittwochs, letzter Mittwoch verpasst: heute ueberfaellig und naechsten Mittwoch als Ausblick.
        val plan = listOf(new("mittwochs", 7, dueIn = -2)).planFrom(friday, 6)

        assertEquals(listOf(0, 5), plan.indices.filter { plan[it].tasks.isNotEmpty() })
        assertEquals(Mark.PREVIEW, plan[5].tasks.single().mark)
    }

    @Test
    fun `nach der Datumsgrenze zaehlt morgen erledigt als heute`() {
        assertTrue(done("Datumsgrenze", 7, daysAgo = -1).isDoneOn(friday))
    }
}
