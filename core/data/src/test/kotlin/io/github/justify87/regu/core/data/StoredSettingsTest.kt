package io.github.justify87.regu.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.flow.first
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

        assertEquals(5, settings.daysAhead.first())
        settings.setDaysAhead(3)
        assertEquals(3, settings.daysAhead.first())
        settings.setDaysAhead(99)
        assertEquals(14, settings.daysAhead.first())
    }
}
