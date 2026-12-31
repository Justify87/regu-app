package io.github.justify87.regu.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
        repository.add("Pflanzen gießen", 3, today)
        repository.add("Fenster putzen", 90, today.minusDays(5))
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
        repository.add("Bad putzen", 10, today.minusDays(15))
        repository.add("Staub wischen", 10, today.minusDays(12))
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
        repository.add("Bad putzen", 10, today)
        val id = repository.tasks.first().single().id

        assertNull(repository.complete(id, today))
        assertEquals(listOf(today), repository.history(id).first())
    }

    private fun assertNotNullId(id: Long?): Long {
        assertNotNull(id)
        return id!!
    }
}
