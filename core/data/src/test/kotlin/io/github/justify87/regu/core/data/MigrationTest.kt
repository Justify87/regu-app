package io.github.justify87.regu.core.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.github.justify87.regu.core.domain.Task
import java.io.File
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
        val repository = RoomTaskRepository(database.taskDao())
        val today = LocalDate.now()

        assertEquals(
            listOf(Task(1, "Pflanzen gießen", 7, today, today.plusDays(7)), Task(5, "Fenster putzen", 7, today, today.plusDays(7))),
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
        val repository = RoomTaskRepository(database.taskDao())

        assertEquals(
            listOf(Task(3, "Bad putzen", 10, LocalDate.ofEpochDay(20012), LocalDate.ofEpochDay(20022), category = null)),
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
        val repository = RoomTaskRepository(database.taskDao())
        val day = LocalDate::ofEpochDay

        assertEquals(
            listOf(Task(3, "Bad", 10, day(20012), day(20022), "Haushalt"), Task(4, "Auto", 7, day(20005), day(20012))),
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
        val repository = RoomTaskRepository(database.taskDao())
        val day = LocalDate::ofEpochDay

        assertEquals(
            listOf(Task(3, "Bad", 10, day(20012), day(20022)), Task(4, "Neu", 7, null, day(20030))),
            repository.tasks.first(),
        )
        repository.uncomplete(3, day(20012)) // Alter Eintrag ohne gemerkten Termin.
        assertEquals(day(20012), repository.tasks.first().first().dueOn)
        database.close()
    }
}
