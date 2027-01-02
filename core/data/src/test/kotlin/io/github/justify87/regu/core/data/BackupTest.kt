package io.github.justify87.regu.core.data

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.UserSettings
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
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
    private val settings = KeptSettings()
    private val repository = RoomTaskRepository(database.taskDao(), settings)
    private val backup = FileBackup(database.taskDao(), settings, context.contentResolver)
    private val file = File(context.cacheDir, "regu.json")
    private val uri = Uri.fromFile(file).toString()

    @After fun close() = database.close()

    /** Alles außer den Kennungen, die beim Import neu vergeben werden. */
    private suspend fun everything() = database.taskDao().everything().tasks

    private suspend fun fill() {
        database.taskDao().insertRecord(record("Bad \"putzen\" 🛁", 10, today.minusDays(15), "Haushalt"))
        database.taskDao().insertRecord(record("Ölstand prüfen", 90, today))
        repository.add(input("Noch nie gemacht", 7, today.plusDays(3)))
        val id = repository.tasks.first().first().id
        repository.complete(id, today.minusDays(4))
        repository.complete(id, today)
    }

    private suspend fun readAll() = backup.read(uri) as BackupContent.Tasks

    private suspend fun readTasks() = readAll().tasks

    @Test
    fun `Export und Import in eine leere App bringt alles samt Verlauf zurueck`() = runTest {
        fill()
        val before = everything()

        assertEquals(3, backup.export(uri))
        repository.tasks.first().forEach { repository.delete(it.id) }
        assertEquals(0, everything().size)

        backup.import(readAll(), replace = false)
        assertEquals(before, everything())
        assertEquals(3, before.first().history.size)
    }

    @Test
    fun `Ersetzen entfernt vorhandene Aufgaben, Hinzufuegen behaelt sie`() = runTest {
        fill()
        backup.export(uri)
        val saved = everything()
        database.taskDao().insertRecord(record("Neu", 3, today))

        backup.import(readAll(), replace = true)
        assertEquals(saved, everything())

        backup.import(readAll(), replace = false)
        assertEquals(saved + saved, everything())
    }

    @Test
    fun `Einstellungen kommen beim Ersetzen und in die leere App zurueck, beim Hinzufuegen nicht`() = runTest {
        val chosen = UserSettings(daysAhead = 9, showDone = false, taskColors = TaskColors(Palette.TRAFFIC, lastAfter = 8, done = Shade(0.8f, 0.1f, 200f)))
        fill()
        settings.change { chosen }
        backup.export(uri)
        settings.change { UserSettings() }

        backup.import(readAll(), replace = false)
        assertEquals(UserSettings(), settings.current.value)
        backup.import(readAll(), replace = true)
        assertEquals(chosen, settings.current.value)

        settings.change { UserSettings() }
        repository.tasks.first().forEach { repository.delete(it.id) }
        backup.import(readAll(), replace = false)
        assertEquals(chosen, settings.current.value)
    }

    @Test
    fun `ohne oder mit unlesbaren Einstellungen bleiben die Aufgaben lesbar`() {
        fun decode(settings: String) = BackupFormat.decode("""{"format":"regu-backup","version":4,$settings"tasks":[]}""") as BackupContent.Tasks
        assertNull(decode("").settings)
        assertNull(decode("\"settings\":{\"daysAhead\":\"viele\"},").settings)
        assertEquals(UserSettings(daysAhead = 3), decode("\"settings\":{\"daysAhead\":3,\"neu\":1.5},").settings)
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
        assertEquals(BackupContent.TooNew, BackupFormat.decode(file(task, version = 5)))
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
    fun `Notiz, Ende und jede Art von Regel stehen in der Sicherung`() = runTest {
        allKindsOfRules(today).forEach { repository.add(TaskInput("a", it, note = "Zeile 1\nZeile 2")) }
        val once = Recurrence(today, RepeatUnit.DAY, until = today, counted = true)
        repository.add(TaskInput("beendet", once))
        repository.complete(repository.tasks.first().last().id, today)
        val before = everything()
        assertNull(before.last().dueOn)

        backup.export(uri)

        assertEquals(before, readTasks())
    }

    @Test
    fun `Icons und Farben kommen beim Einspielen zurueck`() = runTest {
        val look = CategoryLook(IconChoice("Besen", IconStyle.CLEAR), CategoryColor.VIOLET)
        repository.add(input("Bad", 7, today, "Haushalt").copy(icon = IconChoice("Dusche")))
        repository.add(input("Hund", 7, today, "Tiere").copy(icon = IconChoice("Hund", IconStyle.DUOTONE)))
        repository.setCategory(emptyList(), null, mapOf("Haushalt" to look, "Weg" to look))
        settings.change { it.copy(iconStyle = IconStyle.COLORFUL) }
        val before = database.taskDao().everything()
        assertEquals("ohne Aufgabe keine Kategorie", mapOf("Haushalt" to look), before.looks)
        backup.export(uri)

        // Eine andere Kategorie mit eigenem Icon bleibt beim Hinzufuegen, wie sie ist.
        val own = look.copy(color = CategoryColor.PINK)
        repository.setCategory(emptyList(), null, mapOf("Haushalt" to own))
        backup.import(readAll(), replace = false)
        assertEquals(own, repository.looks.first().getValue("Haushalt"))

        backup.import(readAll(), replace = true)
        assertEquals(before, database.taskDao().everything())
        assertEquals(mapOf("Haushalt" to look), repository.looks.first())
        assertEquals(IconStyle.COLORFUL, settings.current.value.iconStyle)
    }

    @Test
    fun `unbekannte Stile und Farben aus einer neueren Version stoeren nicht`() {
        val task = """{"title":"a","intervalDays":7,"completedOn":["2026-12-31"],"icon":{"motif":"Drache","style":"NEON"}}"""
        val look = """{"name":"Haus","icon":{"motif":"Haus","style":"NEON"},"color":"GOLD"}"""
        val content = BackupFormat.decode("""{"format":"regu-backup","version":4,"categories":[$look],"tasks":[$task]}""") as BackupContent.Tasks
        assertEquals(IconChoice("Drache"), content.tasks.single().icon)
        assertEquals(mapOf("Haus" to CategoryLook(IconChoice("Haus"), CategoryColor.BLUE)), content.looks)
    }

    @Test
    fun `Dateien bis Version 3 werden zu Wochen und Monaten, unsinnige Regeln abgelehnt`() {
        fun decode(task: String, version: Int) =
            BackupFormat.decode("""{"format":"regu-backup","version":$version,"tasks":[$task]}""")
        val old = """{"title":"a","intervalDays":30,"dueOn":"2027-01-12","completedOn":[]}"""
        val task = (decode(old, 3) as BackupContent.Tasks).tasks.single()
        assertEquals(Recurrence.ofDays(30, LocalDate.of(2027, 1, 12)), task.rule)
        assertEquals(LocalDate.of(2027, 1, 12), task.dueOn)

        val new = """{"title":"a","completedOn":[],"dueOn":"2027-01-12","repeat":{"start":"2027-01-12","unit":"WEEK",""" +
            """"every":1,"weekdays":[2],"monthDays":[],"months":[],"counted":false}}"""
        assertEquals(1, (decode(new, 4) as BackupContent.Tasks).tasks.size)
        listOf("WEEK" to "HOUR", "[2]" to "[8]", "[2]" to "[]", "\"every\":1" to "\"every\":0", "\"months\":[]" to "\"months\":[13]")
            .forEach { (from, to) -> assertEquals(to, BackupContent.Unreadable, decode(new.replace(from, to), 4)) }
    }

    @Test
    fun `eine fehlende Datei fuehrt zu einer Meldung statt zum Absturz`() = runTest {
        val missing = Uri.fromFile(File(context.cacheDir, "gibt/es/nicht.json")).toString()

        assertEquals(BackupContent.Unreadable, backup.read(missing))
        assertNull(backup.export(missing))
    }
}

internal class KeptSettings : Settings {
    override val current = MutableStateFlow(UserSettings())

    override suspend fun change(change: (UserSettings) -> UserSettings) = current.update(change)
}
