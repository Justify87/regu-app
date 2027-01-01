package io.github.justify87.regu.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.justify87.regu.core.domain.AppColor
import io.github.justify87.regu.core.domain.Brightness
import io.github.justify87.regu.core.domain.UserSettings
import java.io.File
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
        val chosen = UserSettings(7, showDone = false, Brightness.DARK, AppColor.GREEN, readNames = false)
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
}
