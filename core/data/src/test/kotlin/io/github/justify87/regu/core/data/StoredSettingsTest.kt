package io.github.justify87.regu.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.justify87.regu.core.domain.AppColor
import io.github.justify87.regu.core.domain.Brightness
import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.core.domain.Gradient
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.Stop
import io.github.justify87.regu.core.domain.Strength
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.UserSettings
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Unter Windows nur mit Robolectric: Sonst ersetzt DataStore eine vorhandene Datei nicht. */
@RunWith(RobolectricTestRunner::class)
class StoredSettingsTest {
    @get:Rule val folder = TemporaryFolder()

    private val ownColors = TaskColors(
        palette = Palette.OWN,
        own = Gradient(Shade(0.9f, 0.05f, 150f), listOf(Stop(0f, null), Stop(0.25f, Shade(0.89f, 0.15f, 91f)), Stop(1f, Shade(0.4f, 0.13f, 27.5f)))),
        lastAfter = 8,
        fixedDays = true,
        place = ColorPlace.RING,
        strength = Strength.SOFT,
        inSteps = true,
        done = Shade(0.8f, 0.1f, 200f),
    )

    @Test
    fun `fuenf Tage sind voreingestellt, Aenderungen bleiben in den Grenzen`() = runTest {
        val file = File(folder.root, "settings.preferences_pb")
        val settings = StoredSettings(PreferenceDataStoreFactory.create(scope = backgroundScope) { file })

        assertEquals(UserSettings(daysAhead = 5), settings.current.first())
        settings.change { it.copy(daysAhead = 3) }
        assertEquals(3, settings.current.first().daysAhead)
        settings.change { it.copy(daysAhead = 99) }
        assertEquals(14, settings.current.first().daysAhead)
    }

    @Test
    fun `alle Einstellungen sind nach dem Neustart noch da`() = runTest {
        val file = File(folder.root, "settings.preferences_pb")
        val pauses = listOf(Pause(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 15)), Pause(LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 19)))
        val chosen = UserSettings(7, showDone = false, Brightness.DARK, AppColor.GREEN, readNames = false, ownColors, pauses, dayStartsAt = 4, IconStyle.DUOTONE)
        val first = CoroutineScope(Job())
        StoredSettings(PreferenceDataStoreFactory.create(scope = first) { file }).change { chosen }
        first.coroutineContext.job.cancelAndJoin() // gibt die Datei frei, wie beim Beenden der App

        assertEquals(chosen, StoredSettings(PreferenceDataStoreFactory.create(scope = backgroundScope) { file }).current.first())
    }

    @Test
    fun `Unbekanntes aus einer neueren Version bekommt die Voreinstellung`() = runTest {
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { File(folder.root, "settings.preferences_pb") }
        store.edit { it[stringPreferencesKey("color")] = "PINK" }

        assertEquals(UserSettings(), StoredSettings(store).current.first())
    }

    @Test
    fun `unlesbare Pausen fallen weg, die anderen bleiben`() {
        val good = Pause(LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 19))
        for (broken in listOf("", "x", "2027-01-05", "2027-02-30/2027-03-01", "2027-01-05/2027-01-05", "2027-01-05/2027-01-06/2027-01-07")) {
            assertEquals(broken, listOf(good), "$broken|2027-01-05/2027-01-19".toPauses())
        }
        assertEquals(emptyList<Pause>(), "".toPauses())
    }

    @Test
    fun `unlesbare eigene Farben fallen weg, der Rest bleibt`() = runTest {
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { File(folder.root, "settings.preferences_pb") }
        val settings = StoredSettings(store)
        for (broken in listOf("", "-", "-|0.0:-", "-|a:-|1.0:-", "-|0.0:-|NaN:-")) {
            settings.change { UserSettings(taskColors = ownColors) }
            store.edit { it[stringPreferencesKey("ownColors")] = broken }

            assertEquals(broken, ownColors.copy(palette = Palette.WARM, own = null), settings.current.first().taskColors)
        }
    }
}
