package io.github.justify87.regu.core.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.AutoBackupState
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.Brightness
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.SampleSet
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.Today
import io.github.justify87.regu.core.domain.UserSettings
import java.io.File
import java.time.LocalDate
import java.time.Period
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TestModeTest {
    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val day = LocalDate.of(2027, 1, 2)
    private val own = UserSettings(daysAhead = 3, taskColors = TaskColors(Palette.TRAFFIC), pauses = listOf(Pause(day.minusDays(9), day.minusDays(2))))
    private var backups = 0

    private val autoBackup = object : AutoBackup {
        override val state = flowOf(AutoBackupState())
        override suspend fun use(folder: String) = false
        override suspend fun stop() = Unit
        override fun saveIfChanged() {
            backups++
        }
        override suspend fun failureSeen() = Unit
    }

    /** Die App von einem Start bis zum Beenden. */
    private inner class Running(val scope: CoroutineScope) {
        private fun preferences(name: String) = PreferenceDataStoreFactory.create(scope = scope) { File(folder.root, "$name.preferences_pb") }
        private val kept = TestModeStore(preferences("testmode"))
        val stocks = Stocks(
            real = Stock(context, ReguDatabase.open(context), StoredSettings(preferences("settings"))),
            test = Stock(context, ReguDatabase.open(context, "regu-test.db"), StoredSettings(preferences("settings-test"))),
            testMode = kept.on,
        )
        val tasks = CurrentTasks(stocks)
        val settings = CurrentSettings(stocks)
        val backup = CurrentBackup(stocks)
        val testMode = StoredTestMode(kept, stocks, autoBackup, Today { flowOf(day) }, german = { true })
        val today = SystemToday(context, settings, kept.daysAhead) { day.atTime(12, 0) }

        suspend fun titles() = tasks.tasks.first().map { it.title }

        suspend fun real() = stocks.real.database.taskDao().everything() to stocks.real.settings.current.first()
    }

    private suspend fun CoroutineScope.run(block: suspend Running.() -> Unit) {
        val job = Job(coroutineContext.job)
        val app = Running(CoroutineScope(coroutineContext + job))
        app.block()
        app.stocks.real.database.close()
        app.stocks.test.database.close()
        job.cancelAndJoin()
    }

    private suspend fun Running.fill() {
        stocks.real.database.taskDao().insertRecord(record("Eigene Aufgabe", 7, day.minusDays(3), "Haushalt"))
        tasks.setCategory(emptyList(), null, mapOf("Haushalt" to CategoryLook(IconChoice("Haus"), CategoryColor.VIOLET)))
        settings.change { own }
    }

    @Test
    fun `der echte Bestand bleibt unberuehrt, auch ueber einen Neustart`() = runTest {
        var before: Any? = null
        run {
            fill()
            before = real()
            testMode.turnOn()

            assertEquals(1, backups)
            assertEquals(24, titles().size)
            assertFalse("Eigene Aufgabe" in titles())
            assertEquals(own.copy(pauses = emptyList()), settings.current.first())

            val some = tasks.tasks.first()
            tasks.complete(some[0].id, day)
            tasks.delete(some[1].id)
            tasks.add(input("Im Test angelegt", 3, day))
            tasks.setCategory(listOf(some[2].id), "Haushalt", mapOf("Haushalt" to null))
            settings.change { it.copy(brightness = Brightness.DARK, daysAhead = 9, pauses = listOf(Pause(day, day.plusDays(3)))) }
        }
        run {
            assertTrue(testMode.state.first().on)
            assertTrue("Im Test angelegt" in titles())
            assertEquals(9, settings.current.first().daysAhead)
            assertEquals(before, real())

            testMode.turnOff()

            assertEquals(listOf("Eigene Aufgabe"), titles())
            assertEquals(own, settings.current.first())
            assertEquals(before, real())
        }
    }

    @Test
    fun `Einspielen mit Ersetzen trifft im Testmodus nur die Beispielaufgaben`() = runTest {
        run {
            fill()
            val file = File(folder.root, "eigene.json").toURI().toString()
            assertEquals(1, backup.export(file))
            val before = real()
            testMode.turnOn()

            val content = backup.read(file) as BackupContent.Tasks
            backup.import(content.copy(settings = UserSettings(daysAhead = 14)), replace = true)

            assertEquals(listOf("Eigene Aufgabe"), titles())
            assertEquals(14, settings.current.first().daysAhead)
            tasks.delete(tasks.tasks.first().single().id)
            assertEquals(before, real())
        }
    }

    @Test
    fun `jedes neue Einschalten beginnt frisch, doppeltes verwirft nichts`() = runTest {
        run {
            fill()
            testMode.turnOn()
            tasks.add(input("Im Test angelegt", 3, day))
            testMode.turnOn()
            assertEquals(25, titles().size)

            testMode.turnOff()
            testMode.turnOn()
            assertEquals(24, titles().size)
            assertFalse("Im Test angelegt" in titles())
        }
    }

    @Test
    fun `der vorgestellte Tag uebersteht den Neustart und endet mit dem Testmodus`() = runTest {
        run {
            testMode.skip(Period.ofDays(1)) // ohne Testmodus geschieht nichts
            assertEquals(day, today.observe().first())
            testMode.turnOn()
            testMode.skip(Period.ofMonths(1))
            testMode.skip(Period.ofDays(1))
        }
        run {
            assertEquals(LocalDate.of(2027, 2, 3), today.observe().first())
            testMode.turnOff()
            assertEquals(day, today.observe().first())
            testMode.turnOn()
            assertEquals(day, today.observe().first())
        }
    }

    @Test
    fun `zurueck zum echten Datum ist wieder offen, was danach erledigt wurde`() = runTest {
        run {
            testMode.turnOn()
            val all = tasks.tasks.first()
            tasks.complete(all[0].id, day) // heute, das bleibt
            suspend fun everything() = stocks.test.database.taskDao().everything()
            val before = everything()

            repeat(3) {
                testMode.skip(Period.ofWeeks(1))
                all.forEach { tasks.complete(it.id, today.observe().first()) }
            }
            testMode.backToRealDay()

            assertEquals(day, today.observe().first())
            assertEquals(before, everything())
        }
    }

    @Test
    fun `Neu befuellen verwirft nur die Aenderungen im Testmodus`() = runTest {
        run {
            fill()
            val before = real()
            testMode.refill(SampleSet.MANY) // ohne Testmodus geschieht nichts
            assertEquals(listOf("Eigene Aufgabe"), titles())
            testMode.turnOn()
            settings.change { it.copy(daysAhead = 14) }
            testMode.skip(Period.ofWeeks(1))

            testMode.refill(SampleSet.MANY)
            assertEquals(500, titles().size)
            assertEquals(3, settings.current.first().daysAhead)
            assertEquals(day, today.observe().first())

            tasks.delete(tasks.tasks.first().first().id)
            testMode.refill(SampleSet.EVERYDAY)
            assertEquals(24, titles().size)
            assertEquals(before, real())
        }
    }
}
