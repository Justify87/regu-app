package io.github.justify87.regu.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.UrgencyLevel
import io.github.justify87.regu.core.domain.rankedOn
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TaskPersistenceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val today = LocalDate.of(2026, 12, 31)
    private var database = ReguDatabase.open(context)
    private val repository get() = RoomTaskRepository(database.taskDao())

    @After fun close() = database.close()

    @Test
    fun `Aufgaben sind nach dem Schliessen und erneuten Oeffnen noch da`() = runTest {
        repository.add(input("Pflanzen gießen", 3, today))
        repository.add(input("Fenster putzen", 90, today.minusDays(5)))
        val before = repository.tasks.first()
        database.close()

        database = ReguDatabase.open(context)

        assertEquals(before, repository.tasks.first())
        assertEquals(listOf("Pflanzen gießen", "Fenster putzen"), before.map { it.title })
        assertEquals(listOf(3, 90), before.map { it.intervalDays })
        assertEquals(listOf(today, today.minusDays(5)), before.map { it.lastDone })
    }

    @Test
    fun `Abhaken und Rueckgaengig stellt exakt den alten Zustand her`() = runTest {
        repository.add(input("Bad putzen", 10, today.minusDays(15)))
        repository.add(input("Staub wischen", 10, today.minusDays(12)))
        val before = repository.tasks.first()
        val id = before.first().id
        val historyBefore = repository.history(id).first()
        assertEquals(UrgencyLevel.RED, before.rankedOn(today).first().urgency.level)

        val completion = repository.complete(id, today)

        val done = repository.tasks.first().rankedOn(today)
        assertEquals("Bad putzen", done.last().task.title)
        assertEquals(UrgencyLevel.NEUTRAL, done.last().urgency.level)
        assertEquals(listOf(today, today.minusDays(15)), repository.history(id).first())

        repository.undo(assertNotNullId(completion))

        assertEquals(before, repository.tasks.first())
        assertEquals(historyBefore, repository.history(id).first())
    }

    @Test
    fun `zweimal am selben Tag abhaken zaehlt nur einmal`() = runTest {
        repository.add(input("Bad putzen", 10, today))
        val id = repository.tasks.first().single().id

        assertNull(repository.complete(id, today))
        assertEquals(listOf(today), repository.history(id).first())
    }

    @Test
    fun `Haken zuruecknehmen entfernt nur heute, auch den einzigen Eintrag`() = runTest {
        repository.add(input("Bad putzen", 10, today.minusDays(15)))
        val id = repository.tasks.first().single().id
        val before = repository.tasks.first()
        repository.complete(id, today)

        repository.uncomplete(id, today)
        assertEquals(before, repository.tasks.first())

        repository.add(TaskInput("Neu", 7, lastDone = null, firstDue = today))
        val fresh = repository.tasks.first().last()
        repository.complete(fresh.id, today)
        assertEquals(today.plusDays(7), repository.tasks.first().last().dueOn)
        repository.uncomplete(fresh.id, today)
        assertEquals(fresh, repository.tasks.first().last())
        assertEquals(today, fresh.dueOn)
    }

    @Test
    fun `Loeschen und Rueckgaengig bringt Aufgabe samt Verlauf unveraendert zurueck`() = runTest {
        repository.add(input("Bad putzen", 10, today.minusDays(15), "Haushalt"))
        repository.add(input("Staub wischen", 7, today))
        val before = repository.tasks.first()
        val id = before.first().id
        repository.complete(id, today.minusDays(3))
        val tasksBefore = repository.tasks.first()
        val historyBefore = repository.history(id).first()

        val deleted = repository.delete(id)!!
        assertEquals(listOf("Staub wischen"), repository.tasks.first().map { it.title })
        assertEquals(emptyList<LocalDate>(), repository.history(id).first())

        repository.restore(deleted)
        assertEquals(tasksBefore, repository.tasks.first())
        assertEquals(historyBefore, repository.history(id).first())
        assertNull(repository.delete(999))
    }

    @Test
    fun `Bearbeiten ohne neuen Tag laesst den Verlauf in Ruhe`() = runTest {
        repository.add(input("Bad", 10, today.minusDays(9)))
        val id = repository.tasks.first().single().id
        repository.complete(id, today.minusDays(2))

        repository.update(id, input("Bad putzen", 14, today.minusDays(2), "Haushalt"))

        assertEquals(
            Task(id, "Bad putzen", 14, today.minusDays(2), today.minusDays(2), "Haushalt"),
            repository.tasks.first().single(),
        )
        assertEquals(listOf(today.minusDays(2), today.minusDays(9)), repository.history(id).first())
    }

    @Test
    fun `ein anderer Tag bei zuletzt erledigt berichtigt den juengsten Eintrag`() = runTest {
        repository.add(input("Bad", 10, today.minusDays(20)))
        val id = repository.tasks.first().single().id
        repository.complete(id, today.minusDays(10))
        repository.complete(id, today.minusDays(5))

        repository.update(id, input("Bad", 10, today.minusDays(1)))
        assertEquals(listOf(1L, 10L, 20L).map(today::minusDays), repository.history(id).first())

        repository.update(id, input("Bad", 10, today.minusDays(15)))
        assertEquals(listOf(15L, 20L).map(today::minusDays), repository.history(id).first())
    }

    @Test
    fun `der erste Termin laesst sich verschieben, solange nichts erledigt ist`() = runTest {
        repository.add(TaskInput("Neu", 7, lastDone = null, firstDue = today))
        val id = repository.tasks.first().single().id

        repository.update(id, TaskInput("Neu", 7, lastDone = null, firstDue = today.plusDays(2)))

        assertEquals(today.plusDays(2), repository.tasks.first().single().dueOn)
        assertEquals(emptyList<LocalDate>(), repository.history(id).first())
    }

    private fun assertNotNullId(id: Long?): Long {
        assertNotNull(id)
        return id!!
    }
}
