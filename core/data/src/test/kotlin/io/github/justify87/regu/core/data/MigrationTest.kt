package io.github.justify87.regu.core.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskInput
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    private fun task(id: Long, title: String, days: Int, lastDone: LocalDate?, dueOn: LocalDate, category: String? = null) =
        Task(id, title, Recurrence.ofDays(days, dueOn), lastDone, dueOn, category)

    /** Baut die Datenbank genau so auf, wie es die eingecheckte Schemadatei beschreibt. */
    private fun createDatabase(version: Int, fill: SQLiteDatabase.() -> Unit) {
        val schema = File("schemas/${ReguDatabase::class.qualifiedName}/$version.json").readText()
        val json = JSONObject(schema).getJSONObject("database")
        val file = context.getDatabasePath("regu.db").apply { parentFile!!.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            val entities = json.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val sql = entity.getString("createSql")
                db.execSQL(sql.replace("\${TABLE_NAME}", entity.getString("tableName")))
                val indices = entity.optJSONArray("indices") ?: continue
                for (n in 0 until indices.length()) {
                    val index = indices.getJSONObject(n).getString("createSql")
                    db.execSQL(index.replace("\${TABLE_NAME}", entity.getString("tableName")))
                }
            }
            val setup = json.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) db.execSQL(setup.getString(i))
            db.version = version
            db.fill()
        }
    }

    @Test
    fun `Aufgaben aus Version 1 bekommen alle 7 Tage und gelten als heute erledigt`() = runTest {
        createDatabase(version = 1) {
            execSQL("INSERT INTO tasks (id, title) VALUES (1, 'Pflanzen gießen'), (5, 'Fenster putzen')")
        }

        // Room prüft beim Öffnen selbst, ob der Aufbau nach der Migration stimmt.
        val database = ReguDatabase.open(context)
        val repository = RoomTaskRepository(database.taskDao(), KeptSettings())
        val today = LocalDate.now()

        assertEquals(
            listOf(task(1, "Pflanzen gießen", 7, today, today.plusDays(7)), task(5, "Fenster putzen", 7, today, today.plusDays(7))),
            repository.tasks.first(),
        )
        database.taskDao().insertRecord(record("Neu", 10, today))
        assertEquals(listOf(1L, 5L, 6L), repository.tasks.first().map { it.id })
        database.close()
    }

    @Test
    fun `Aufgaben aus Version 2 behalten Rhythmus und Verlauf`() = runTest {
        createDatabase(version = 2) {
            execSQL("INSERT INTO tasks (id, title, intervalDays) VALUES (3, 'Bad putzen', 10)")
            execSQL("INSERT INTO completions (taskId, day) VALUES (3, 20000), (3, 20012)")
        }

        val database = ReguDatabase.open(context)
        val repository = RoomTaskRepository(database.taskDao(), KeptSettings())

        assertEquals(
            listOf(task(3, "Bad putzen", 10, LocalDate.ofEpochDay(20012), LocalDate.ofEpochDay(20022))),
            repository.tasks.first(),
        )
        assertEquals(listOf(20012L, 20000L).map(LocalDate::ofEpochDay), repository.history(3).first())
        database.close()
    }

    @Test
    fun `Aufgaben aus Version 3 behalten alles und stehen an ihrem bisherigen Termin`() = runTest {
        createDatabase(version = 3) {
            execSQL("INSERT INTO tasks (id, title, intervalDays, category) VALUES (3, 'Bad', 10, 'Haushalt'), (4, 'Auto', 7, NULL)")
            execSQL("INSERT INTO completions (taskId, day) VALUES (3, 20000), (3, 20012), (4, 20005)")
        }

        val database = ReguDatabase.open(context)
        val repository = RoomTaskRepository(database.taskDao(), KeptSettings())
        val day = LocalDate::ofEpochDay

        assertEquals(
            listOf(task(3, "Bad", 10, day(20012), day(20022), "Haushalt"), task(4, "Auto", 7, day(20005), day(20012))),
            repository.tasks.first(),
        )
        assertEquals(listOf(day(20012), day(20000)), repository.history(3).first())
        database.close()
    }

    @Test
    fun `Aufgaben aus Version 4 behalten ihren Termin, erledigt oder nicht`() = runTest {
        createDatabase(version = 4) {
            execSQL("INSERT INTO tasks (id, title, intervalDays, firstDue) VALUES (3, 'Bad', 10, 19990), (4, 'Neu', 7, 20030)")
            execSQL("INSERT INTO completions (taskId, day) VALUES (3, 20000), (3, 20012)")
        }

        val database = ReguDatabase.open(context)
        val repository = RoomTaskRepository(database.taskDao(), KeptSettings())
        val day = LocalDate::ofEpochDay

        assertEquals(
            listOf(task(3, "Bad", 10, day(20012), day(20022)), task(4, "Neu", 7, null, day(20030))),
            repository.tasks.first(),
        )
        repository.uncomplete(3, day(20012)) // Alter Eintrag ohne gemerkten Termin.
        assertEquals(day(20012), repository.tasks.first().first().dueOn)
        database.close()
    }

    @Test
    fun `Aufgaben aus Version 5 behalten Termin und Verlauf und bekommen Wochen und Monate`() = runTest {
        // Jeder Wochentag, jeder Tag im Monat und alle drei Arten von Abstand.
        val intervals = listOf(1, 7, 10, 14, 30, 90, 210, 365)
        val expected = (0L until 400L).map { n -> Triple(n + 1, intervals[(n % intervals.size).toInt()], 20000 + n) }
        createDatabase(version = 5) {
            expected.forEach { (id, days, due) ->
                execSQL("INSERT INTO tasks (id, title, intervalDays, category, firstDue) VALUES ($id, 'Bad', $days, 'Haushalt', $due)")
                execSQL("INSERT INTO completions (taskId, day, dueBefore) VALUES ($id, 19000, 18999), ($id, 19001, NULL)")
            }
        }

        val database = ReguDatabase.open(context)
        val repository = RoomTaskRepository(database.taskDao(), KeptSettings())
        val day = LocalDate::ofEpochDay

        assertEquals(
            expected.map { (id, days, due) -> task(id, "Bad", days, day(19001), day(due), "Haushalt") },
            repository.tasks.first(),
        )
        assertEquals(listOf(day(19001), day(19000)), repository.history(400).first())
        repository.uncomplete(400, day(19000))
        assertEquals("gemerkter Termin", day(18999), repository.tasks.first().last().dueOn)

        // Der Verlauf haengt weiter an der Aufgabe.
        repository.delete(400)
        assertEquals(emptyList<LocalDate>(), repository.history(400).first())
        database.close()
    }

    @Test
    fun `Aufgaben aus Version 6 bleiben gleich, danach lassen sich Icons speichern`() = runTest {
        createDatabase(version = 6) {
            execSQL(
                "INSERT INTO tasks (id, title, category, note, dueOn, start, unit, every, weekdays, monthDays, months, counted) VALUES " +
                    "(3, 'Bad', 'Haushalt', 'Mit Essig', 20020, 20006, 'WEEK', 2, 1, 0, 0, 0), (4, 'Ende', NULL, NULL, NULL, 20006, 'DAY', 1, 0, 0, 0, 0)",
            )
            execSQL("INSERT INTO completions (taskId, day, dueBefore) VALUES (3, 20006, 20006)")
        }

        val database = ReguDatabase.open(context)
        val repository = RoomTaskRepository(database.taskDao(), KeptSettings())
        val day = LocalDate::ofEpochDay
        val (bath, ended) = repository.tasks.first()

        assertEquals(Task(3, "Bad", Recurrence(day(20006), RepeatUnit.WEEK, 2, setOf(DayOfWeek.MONDAY)), day(20006), day(20020), "Haushalt", "Mit Essig"), bath)
        assertEquals(null, ended.dueOn)
        assertEquals(emptyMap<String, CategoryLook>(), repository.looks.first())

        val look = CategoryLook(IconChoice("Besen"), CategoryColor.GREEN)
        repository.update(3, TaskInput("Bad", rule = null, category = "Haushalt", icon = IconChoice("Dusche", IconStyle.CLEAR)))
        repository.setCategory(listOf(4), "Haushalt", mapOf("Haushalt" to look))
        assertEquals(IconChoice("Dusche", IconStyle.CLEAR), repository.tasks.first().first().icon)
        assertEquals(mapOf("Haushalt" to look), repository.looks.first())
        database.close()
    }
}
