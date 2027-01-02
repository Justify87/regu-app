package io.github.justify87.regu.feature.tasks

import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import java.lang.reflect.Proxy
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TaskUndoTest {
    private val day = LocalDate.of(2027, 1, 1)

    private val repository = CategoryRepository(
        listOf("Garten", "Garten", "Haus", null).mapIndexed { i, name ->
            Task(i.toLong(), "a$i", Recurrence.ofDays(7, day), lastDone = null, dueOn = day, category = name)
        },
    )
    private val undo = TaskUndo(repository, object : Today { override fun observe() = flowOf(day) })

    private suspend fun categories() = repository.tasks.first().map { it.category }

    @Test
    fun `eine Kategorie heisst anders und nach Rueckgaengig wieder wie vorher`() = runTest {
        undo.changeCategory("Garten", "Hof")
        assertEquals(listOf("Hof", "Hof", "Haus", null), categories())

        undo.undo(undo.lastStep.value!!)
        assertEquals(listOf("Garten", "Garten", "Haus", null), categories())
        assertNull(undo.lastStep.value)
    }

    @Test
    fun `gleicher Name legt zusammen, Rueckgaengig trennt wieder genau so`() = runTest {
        undo.changeCategory("Garten", "haus")
        assertEquals(listOf("Haus", "Haus", "Haus", null), categories())

        undo.undo(undo.lastStep.value!!)
        assertEquals(listOf("Garten", "Garten", "Haus", null), categories())
    }

    @Test
    fun `entfernen laesst die Aufgaben stehen`() = runTest {
        undo.changeCategory("Garten", null)
        assertEquals(listOf(null, null, "Haus", null), categories())
    }

    @Test
    fun `Gross und klein laesst sich aendern, ohne Aenderung gibt es nichts zurueckzunehmen`() = runTest {
        undo.changeCategory("Garten", "Garten")
        assertNull(undo.lastStep.value)
        undo.changeCategory("Garten", "GARTEN")
        assertEquals(listOf("GARTEN", "GARTEN", "Haus", null), categories())
    }

    private val flower = CategoryLook(IconChoice("Blume"), CategoryColor.GREEN)
    private val house = CategoryLook(IconChoice("Haus"), CategoryColor.GREY)

    private suspend fun looks() = repository.looks.first()

    @Test
    fun `Icon und Farbe ziehen beim Umbenennen mit um und kommen beim Entfernen und Rueckgaengig zurueck`() = runTest {
        repository.looks.value = mapOf("Garten" to flower, "Hof" to house) // "Hof" trägt keine Aufgabe mehr
        undo.changeCategory("Garten", "Hof")
        assertEquals(mapOf("Hof" to flower), looks())
        undo.undo(undo.lastStep.value!!)
        assertEquals(mapOf("Garten" to flower, "Hof" to house), looks())

        undo.changeCategory("Garten", "GARTEN")
        assertEquals(flower, looks()["GARTEN"])
        undo.undo(undo.lastStep.value!!)

        undo.changeCategory("Garten", null)
        assertEquals(mapOf("Hof" to house), looks())
        undo.undo(undo.lastStep.value!!)
        assertEquals(flower, looks()["Garten"])
    }

    @Test
    fun `beim Zusammenlegen gewinnt das Icon der anderen, ausser hier wurde eben eins gewaehlt`() = runTest {
        repository.looks.value = mapOf("Garten" to flower, "Haus" to house)
        undo.changeCategory("Garten", "haus")
        assertEquals(mapOf("Haus" to house), looks())
        undo.undo(undo.lastStep.value!!)
        assertEquals(mapOf("Garten" to flower, "Haus" to house), looks())

        undo.changeCategory("Garten", "Haus", flower.copy(color = CategoryColor.PINK), newLook = true)
        assertEquals(mapOf("Haus" to flower.copy(color = CategoryColor.PINK)), looks())
        undo.undo(undo.lastStep.value!!)

        undo.changeCategory("Garten", "Haus", look = null, newLook = true) // eben entfernt: die andere behält ihres
        assertEquals(mapOf("Haus" to house), looks())
        undo.undo(undo.lastStep.value!!)

        repository.looks.value = mapOf("Garten" to flower)
        undo.changeCategory("Garten", "Haus")
        assertEquals("hat die andere keins, geht nichts verloren", mapOf("Haus" to flower), looks())
    }

    @Test
    fun `nur das Icon aendern laesst die Aufgaben in Ruhe`() = runTest {
        undo.changeCategory("Garten", "Garten", flower, newLook = true)
        assertEquals(mapOf("Garten" to flower), looks())
        assertEquals(listOf("Garten", "Garten", "Haus", null), categories())
        assertNull(undo.lastStep.value)
    }
}

/** Kann nur, was diese Tests brauchen. Alles andere scheitert sofort. */
internal class CategoryRepository(tasks: List<Task>) : TaskRepository by unused() {
    override val tasks = MutableStateFlow(tasks)

    override val looks = MutableStateFlow(emptyMap<String, CategoryLook>())

    override suspend fun setCategory(taskIds: Collection<Long>, category: String?, looks: Map<String, CategoryLook?>) {
        this.looks.update { now -> (now + looks).mapNotNull { (name, look) -> look?.let { name to it } }.toMap() }
        tasks.update { all -> all.map { if (it.id in taskIds) it.copy(category = category) else it } }
    }
}

private fun unused() = Proxy.newProxyInstance(TaskRepository::class.java.classLoader, arrayOf(TaskRepository::class.java)) { _, method, _ ->
    error("${method.name} wird hier nicht gebraucht")
} as TaskRepository
