package io.github.justify87.regu.core.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleTasksTest {
    /** Ein Schaltjahr und das Jahr danach. */
    private val days = generateSequence(LocalDate.of(2028, 1, 1)) { it.plusDays(1) }.takeWhile { it.year < 2030 }.toList()

    private fun tasks(today: LocalDate) = sampleTasks(today, german = true).tasks.mapIndexed { id, it ->
        Task(id.toLong(), it.title, it.rule, it.history.maxOrNull(), it.dueOn, it.category, it.note, it.icon)
    }

    @Test
    fun `an jedem Tag zeigt Heute Gelb, Orange und Rot, dazu Erledigtes`() = days.forEach { today ->
        val now = tasks(today).planFrom(today, daysAhead = 5).first().tasks
        val late = now.filter { it.mark == Mark.OPEN }.map { TaskColors().lateness(it.task.urgencyOn(today)) }
        assertTrue("$today gelb", late.any { it in 0f..<1f })
        assertTrue("$today orange", late.any { it in 2f..<3f })
        assertTrue("$today rot", late.any { it >= 4f })
        assertTrue("$today erledigt", now.any { it.mark == Mark.DONE })
    }

    @Test
    fun `an jedem Tag gibt es jede Gruppe`() = days.forEach { today ->
        val tasks = tasks(today)
        assertEquals("$today", 24, tasks.map { it.title }.distinct().size)
        fun due(from: Long, to: Long) = tasks.count { it.dueOn != null && it.dueOn in today.plusDays(from)..today.plusDays(to) }
        assertEquals("$today überfällig", 5, due(-7, -1))
        assertTrue("$today heute", due(0, 0) >= 5)
        assertTrue("$today nächste Tage", due(1, 5) >= 5)
        assertTrue("$today später", due(6, 400) >= 2)
        assertEquals("$today beendet", 1, tasks.count { it.dueOn == null })
        assertTrue("$today nie erledigt", tasks.any { it.lastDone == null })
    }

    @Test
    fun `Termin und Verlauf passen an jedem Tag zur Regel`() = days.forEach { today ->
        sampleTasks(today, german = false).tasks.filter { it.dueOn != null }.forEach {
            val name = "$today ${it.title}"
            val due = it.dueOn!!
            assertTrue(name, it.rule.isOn(due))
            assertEquals(name, it.history.size, it.history.distinct().size)
            assertTrue(name, it.history.all { day -> day <= today && day < due })
            it.history.maxOrNull()?.let { last -> assertEquals(name, due, it.rule.nextDue(it.rule.previous(due)!!, last)) }
        }
    }

    @Test
    fun `die Rueckenuebungen sind zehnmal dran`() {
        val exercises = sampleTasks(days.first(), german = true).tasks.single { it.title == "Rückenübungen" }
        assertEquals(10, exercises.rule.from(exercises.rule.start).count())
        assertEquals(4, exercises.history.size)
    }

    @Test
    fun `alle Icons gibt es, und Deutsch und Englisch unterscheiden sich nur im Text`() {
        val german = sampleTasks(days.first(), german = true)
        val english = sampleTasks(days.first(), german = false)
        (german.tasks.mapNotNull { it.icon } + german.looks.values.map { it.icon }).forEach { assertNotNull(it.motif, it.known) }
        assertEquals(4, german.tasks.mapNotNull { it.category }.distinct().size)
        fun BackupContent.Tasks.withoutText() = tasks.map { it.copy(title = "", category = null, note = null) }
        assertEquals(german.withoutText(), english.withoutText())
    }

    @Test
    fun `sehr viele sind 500 verschiedene mit allen Farben, auf Deutsch und Englisch`() {
        val today = days.first()
        listOf(true, false).forEach { german ->
            val many = manyTasks(today, german).tasks
            assertEquals(500, many.map { it.title }.distinct().size)
            assertTrue(many.all { it.rule.isOn(it.dueOn!!) && it.history.size == 10 && it.history.max() <= today })
            val late = many.mapIndexed { id, it -> Task(id.toLong(), it.title, it.rule, it.history.max(), it.dueOn) }
                .filter { it.dueOn!! <= today }.map { TaskColors().lateness(it.urgencyOn(today)) }
            assertTrue(late.any { it < 1f } && late.any { it in 2f..<3f } && late.any { it >= 4f })
        }
    }
}
