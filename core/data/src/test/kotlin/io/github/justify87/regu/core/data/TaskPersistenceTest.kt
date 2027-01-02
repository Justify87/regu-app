package io.github.justify87.regu.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskInput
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
    private val settings = KeptSettings()
    private val repository get() = RoomTaskRepository(database.taskDao(), settings)

    @After fun close() = database.close()

    @Test
    fun `Aufgaben sind nach dem Schliessen und erneuten Oeffnen noch da`() = runTest {
        database.taskDao().insertRecord(record("Pflanzen gießen", 3, today))
        database.taskDao().insertRecord(record("Fenster putzen", 90, today.minusDays(5)))
        val before = repository.tasks.first()
        database.close()

        database = ReguDatabase.open(context)

        assertEquals(before, repository.tasks.first())
        assertEquals(listOf("Pflanzen gießen", "Fenster putzen"), before.map { it.title })
        assertEquals(listOf(3, 90), before.map { it.rule.averageDays })
        assertEquals(listOf(today, today.minusDays(5)), before.map { it.lastDone })
    }

    @Test
    fun `Abhaken und Rueckgaengig stellt exakt den alten Zustand her`() = runTest {
        database.taskDao().insertRecord(record("Bad putzen", 10, today.minusDays(15)))
        database.taskDao().insertRecord(record("Staub wischen", 10, today.minusDays(12)))
        val before = repository.tasks.first()
        val id = before.first().id
        val historyBefore = repository.history(id).first()
        assertEquals(5, before.rankedOn(today).first().urgency.overdueDays)

        val completion = repository.complete(id, today)

        val done = repository.tasks.first().rankedOn(today)
        assertEquals("Bad putzen", done.last().task.title)
        assertEquals(-5, done.last().urgency.overdueDays)
        assertEquals(listOf(today, today.minusDays(15)), repository.history(id).first())

        repository.undo(assertNotNullId(completion))

        assertEquals(before, repository.tasks.first())
        assertEquals(historyBefore, repository.history(id).first())
    }

    @Test
    fun `nach der Pause hakt Vorziehen den verschobenen Termin ab, Rueckgaengig stellt alles wieder her`() = runTest {
        val thursday = LocalDate.of(2027, 1, 7)
        val back = LocalDate.of(2027, 1, 19)
        settings.change { it.copy(pauses = listOf(Pause(LocalDate.of(2027, 1, 5), back))) }
        repository.add(input("Donnerstags", 7, thursday))
        val before = repository.tasks.first()
        val id = before.single().id

        // Der 7. fiel in die Pause, dran ist der 21. Vorgezogen am 19. heisst: erst wieder am 28.
        val completion = repository.complete(id, back)
        assertEquals(LocalDate.of(2027, 1, 28), repository.tasks.first().single().dueOn)
        repository.undo(assertNotNullId(completion))
        assertEquals(before, repository.tasks.first())

        repository.complete(id, back)
        repository.uncomplete(id, back)
        assertEquals(before, repository.tasks.first())
    }

    @Test
    fun `Abhaken und Rueckgaengig in der Pause geht wie immer`() = runTest {
        val thursday = LocalDate.of(2027, 1, 7)
        settings.change { it.copy(pauses = listOf(Pause(LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 19)))) }
        repository.add(input("Donnerstags", 7, thursday))
        val before = repository.tasks.first()
        val id = before.single().id

        val completion = repository.complete(id, thursday.plusDays(1))
        assertEquals(thursday.plusDays(7), repository.tasks.first().single().dueOn)
        repository.undo(assertNotNullId(completion))
        assertEquals(before, repository.tasks.first())
    }

    @Test
    fun `Icon und Farbe ueberstehen Neustart, Loeschen und Rueckgaengig`() = runTest {
        val look = CategoryLook(IconChoice("Besen", IconStyle.DUOTONE), CategoryColor.PINK)
        repository.add(input("Bad putzen", 7, today, "Haushalt").copy(icon = IconChoice("Dusche", IconStyle.COLORFUL)))
        repository.setCategory(emptyList(), null, mapOf("Haushalt" to look))
        val before = repository.tasks.first()
        assertEquals(IconChoice("Dusche", IconStyle.COLORFUL), before.single().icon)
        database.close()
        database = ReguDatabase.open(context)
        assertEquals(before, repository.tasks.first())

        val deleted = repository.delete(before.single().id)!!
        repository.restore(deleted)
        assertEquals(before, repository.tasks.first())
        assertEquals(mapOf("Haushalt" to look), repository.looks.first())

        repository.update(before.single().id, TaskInput("Bad putzen", rule = null))
        assertNull(repository.tasks.first().single().icon)
    }

    @Test
    fun `zweimal am selben Tag abhaken zaehlt nur einmal`() = runTest {
        database.taskDao().insertRecord(record("Bad putzen", 10, today))
        val id = repository.tasks.first().single().id

        assertNull(repository.complete(id, today))
        assertEquals(listOf(today), repository.history(id).first())
    }

    @Test
    fun `Haken zuruecknehmen entfernt nur heute, auch den einzigen Eintrag`() = runTest {
        database.taskDao().insertRecord(record("Bad putzen", 10, today.minusDays(15)))
        val id = repository.tasks.first().single().id
        val before = repository.tasks.first()
        repository.complete(id, today)

        repository.uncomplete(id, today)
        assertEquals(before, repository.tasks.first())

        repository.add(input("Neu", 7, today))
        val fresh = repository.tasks.first().last()
        repository.complete(fresh.id, today)
        assertEquals(today.plusDays(7), repository.tasks.first().last().dueOn)
        repository.uncomplete(fresh.id, today)
        assertEquals(fresh, repository.tasks.first().last())
        assertEquals(today, fresh.dueOn)
    }

    @Test
    fun `Loeschen und Rueckgaengig bringt Aufgabe samt Verlauf unveraendert zurueck`() = runTest {
        database.taskDao().insertRecord(record("Bad putzen", 10, today.minusDays(15), "Haushalt"))
        database.taskDao().insertRecord(record("Staub wischen", 7, today))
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
    fun `Bearbeiten laesst den Verlauf in Ruhe`() = runTest {
        database.taskDao().insertRecord(record("Bad", 10, today.minusDays(9)))
        val id = repository.tasks.first().single().id
        repository.complete(id, today.minusDays(2))

        repository.update(id, input("Bad putzen", 14, today.plusDays(5), "Haushalt"))

        assertEquals(
            Task(id, "Bad putzen", Recurrence.ofDays(14, today.plusDays(5)), today.minusDays(2), today.plusDays(5), "Haushalt"),
            repository.tasks.first().single(),
        )
        assertEquals(listOf(today.minusDays(2), today.minusDays(9)), repository.history(id).first())
    }

    @Test
    fun `spaetes Abhaken verschiebt den Wochentag nicht, Zuruecknehmen stellt den Termin wieder her`() = runTest {
        val friday = LocalDate.of(2027, 1, 1)
        repository.add(input("Bad", 7, friday))
        val id = repository.tasks.first().single().id
        suspend fun due() = repository.tasks.first().single().dueOn

        repository.complete(id, friday.plusDays(16))
        assertEquals(friday.plusDays(21), due())
        repository.uncomplete(id, friday.plusDays(16))
        assertEquals(friday, due())
    }

    @Test
    fun `Nachtragen ergaenzt den Verlauf und verschiebt nur passende Termine`() = runTest {
        val friday = LocalDate.of(2027, 1, 1)
        repository.add(input("Bad", 7, friday))
        val id = repository.tasks.first().single().id
        suspend fun due() = repository.tasks.first().single().dueOn

        repository.backfill(id, friday.minusDays(7))
        assertEquals(friday, due())
        val step = repository.backfill(id, friday.plusDays(1))
        assertEquals(friday.plusDays(7), due())
        repository.undo(assertNotNullId(step))
        assertEquals(friday, due())
        assertEquals(listOf(friday.minusDays(7)), repository.history(id).first())
    }

    @Test
    fun `ohne neue Regel bleiben Termin und Takt beim Bearbeiten unveraendert`() = runTest {
        repository.add(input("Bad", 7, today.minusDays(3)))
        val before = repository.tasks.first().single()

        repository.update(before.id, TaskInput("Bad putzen", rule = null, note = "Mit Essig"))

        assertEquals(before.copy(title = "Bad putzen", note = "Mit Essig"), repository.tasks.first().single())
    }

    @Test
    fun `ein neuer Takt ab heute zaehlt das heute schon Erledigte mit`() = runTest {
        repository.add(input("Bad", 7, today))
        val id = repository.tasks.first().single().id
        suspend fun due() = repository.tasks.first().single().dueOn
        repository.complete(id, today)

        repository.update(id, input("Bad", 3, today))
        assertEquals(today.plusDays(3), due())
        repository.uncomplete(id, today)
        assertEquals(today, due())
    }

    @Test
    fun `nach dem letzten Termin ist die Aufgabe beendet, Zuruecknehmen oeffnet sie wieder`() = runTest {
        val rule = Recurrence(today, RepeatUnit.DAY, every = 2, until = today.plusDays(3), counted = true)
        repository.add(TaskInput("Kur", rule))
        val id = repository.tasks.first().single().id
        suspend fun due() = repository.tasks.first().single().dueOn

        repository.complete(id, today)
        assertEquals(today.plusDays(2), due())
        repository.complete(id, today.plusDays(2))
        assertNull(due())

        // Auch nach Loeschen und Wiederherstellen, wo der alte Termin nicht mehr dabeisteht.
        repository.restore(repository.delete(id)!!)
        assertNull(due())
        repository.uncomplete(id, today.plusDays(2))
        assertEquals(today.plusDays(2), due())
    }

    @Test
    fun `jede Regel kommt unveraendert aus der Datenbank zurueck`() = runTest {
        allKindsOfRules(today).forEach { repository.add(TaskInput("a", it)) }

        assertEquals(allKindsOfRules(today), repository.tasks.first().map { it.rule })
    }

    @Test
    fun `eine andere Kategorie laesst Termin, Notiz und Verlauf in Ruhe`() = runTest {
        listOf("Bad", "Auto").forEach { repository.add(TaskInput(it, Recurrence.ofDays(7, today), "Putzen", "Notiz")) }
        val (bath, car) = repository.tasks.first()
        repository.complete(bath.id, today)
        val before = repository.tasks.first()

        repository.setCategory(listOf(bath.id), "Haus")
        assertEquals(listOf(before[0].copy(category = "Haus"), car), repository.tasks.first())
        repository.setCategory(listOf(bath.id, car.id), null)
        assertEquals(listOf(null, null), repository.tasks.first().map { it.category })
        repository.setCategory(listOf(bath.id, car.id), "Putzen")
        assertEquals(before, repository.tasks.first())
    }

    private fun assertNotNullId(id: Long?): Long {
        assertNotNull(id)
        return id!!
    }

    @Test
    fun `einen Nachtrag zuruecknehmen laesst eine beendete Aufgabe beendet`() = runTest {
        val start = LocalDate.of(2026, 12, 1)
        val rule = Recurrence(start, RepeatUnit.DAY, until = start.plusDays(1))
        repository.add(TaskInput("Medikament", rule))
        val id = repository.tasks.first().single().id
        suspend fun due() = repository.tasks.first().single().dueOn
        val first = repository.complete(id, start.plusDays(1))!!
        assertNull(due())

        val extra = repository.backfill(id, start)!!
        repository.undo(extra)
        assertNull(due())
        assertEquals(listOf(start.plusDays(1)), repository.history(id).first())

        repository.undo(first) // die Erledigung, mit der sie zu Ende ging
        assertEquals(start, due())
    }
}
