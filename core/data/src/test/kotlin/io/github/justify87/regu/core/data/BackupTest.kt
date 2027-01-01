package io.github.justify87.regu.core.data

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.TaskInput
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val today = LocalDate.of(2026, 12, 31)
    private val database = ReguDatabase.open(context)
    private val repository = RoomTaskRepository(database.taskDao())
    private val backup = FileBackup(database.taskDao(), context.contentResolver)
    private val file = File(context.cacheDir, "regu.json")
    private val uri = Uri.fromFile(file).toString()

    @After fun close() = database.close()

    /** Alles außer den Kennungen, die beim Import neu vergeben werden. */
    private suspend fun everything() = database.taskDao().allRecords()

    private suspend fun fill() {
        database.taskDao().insertRecord(record("Bad \"putzen\" 🛁", 10, today.minusDays(15), "Haushalt"))
        database.taskDao().insertRecord(record("Ölstand prüfen", 90, today))
        repository.add(TaskInput("Noch nie gemacht", 7, dueOn = today.plusDays(3)))
        val id = repository.tasks.first().first().id
        repository.complete(id, today.minusDays(4))
        repository.complete(id, today)
    }

    private suspend fun readTasks() = (backup.read(uri) as BackupContent.Tasks).tasks

    @Test
    fun `Export und Import in eine leere App bringt alles samt Verlauf zurueck`() = runTest {
        fill()
        val before = everything()

        assertEquals(3, backup.export(uri))
        repository.tasks.first().forEach { repository.delete(it.id) }
        assertEquals(0, everything().size)

        backup.import(readTasks(), replace = false)
        assertEquals(before, everything())
        assertEquals(3, before.first().history.size)
    }

    @Test
    fun `Ersetzen entfernt vorhandene Aufgaben, Hinzufuegen behaelt sie`() = runTest {
        fill()
        backup.export(uri)
        val saved = everything()
        database.taskDao().insertRecord(record("Neu", 3, today))

        backup.import(readTasks(), replace = true)
        assertEquals(saved, everything())

        backup.import(readTasks(), replace = false)
        assertEquals(saved + saved, everything())
    }

    @Test
    fun `ein kuerzerer Export ueberschreibt einen laengeren vollstaendig`() = runTest {
        file.writeText("x".repeat(100_000))
        fill()
        backup.export(uri)

        assertEquals(everything(), readTasks())
    }

    @Test
    fun `fremde und beschaedigte Dateien werden abgelehnt`() = runTest {
        val task = """{"title":"a","intervalDays":7,"completedOn":["2026-12-31"]}"""
        fun file(tasks: String, version: Int = 1) =
            """{"format":"regu-backup","version":$version,"tasks":[$tasks]}"""

        assertEquals(1, (BackupFormat.decode(file(task)) as BackupContent.Tasks).tasks.size)
        assertEquals(BackupContent.TooNew, BackupFormat.decode(file(task, version = 4)))
        // Alte Dateien ohne ersten Termin bleiben lesbar, neue dürfen einen leeren Verlauf haben.
        val old = (BackupFormat.decode(file(task)) as BackupContent.Tasks).tasks.single()
        assertEquals(today.plusDays(7), old.dueOn)
        val never = """{"title":"a","intervalDays":7,"firstDue":"2027-01-04","completedOn":[]}"""
        assertEquals(LocalDate.of(2027, 1, 4), (BackupFormat.decode(file(never, version = 2)) as BackupContent.Tasks).tasks.single().dueOn)
        // Version 2 mit Verlauf: Auch hier zählte der Rhythmus ab der letzten Erledigung.
        val done = never.replace("[]", "[\"2026-12-31\"]")
        assertEquals(today.plusDays(7), (BackupFormat.decode(file(done, version = 2)) as BackupContent.Tasks).tasks.single().dueOn)
        listOf(
            "", "Hallo", "[]", "{}", """{"format":"anders","version":1,"tasks":[]}""", file(task).dropLast(5),
            file(task.replace("7", "0")), file(task.replace("\"a\"", "\" \"")),
            file(task.replace("2026-12-31", "2026-13-45")), file(task.replace("\"2026-12-31\"", "")),
            file("$task,{}"), file(never.replace("2027-01-04", "morgen"), version = 2),
        ).forEach { assertEquals(it, BackupContent.Unreadable, BackupFormat.decode(it)) }
    }

    @Test
    fun `eine fehlende Datei fuehrt zu einer Meldung statt zum Absturz`() = runTest {
        val missing = Uri.fromFile(File(context.cacheDir, "gibt/es/nicht.json")).toString()

        assertEquals(BackupContent.Unreadable, backup.read(missing))
        assertNull(backup.export(missing))
    }
}
