package io.github.justify87.regu.feature.tasks.settings

import io.github.justify87.regu.core.domain.AutoBackupState
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.TestModeState
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.feature.tasks.PicturesTest
import java.time.LocalDate
import org.junit.Test

class SettingsPicturesTest(look: String) : PicturesTest(look) {
    private val settings = SettingsUiState.Ready(LocalDate.of(2027, 1, 1), UserSettings(), 3, listOf("Garten", "Haushalt"))
    private val categories = CategoriesUiState.Ready(settings.today, mapOf("Garten" to 1, "Haushalt" to 2), null)
    private val links = SettingsLinks({}, {}, {}, {}, {}, {})

    @Test
    fun einstellungen() = show("einstellungen") { SettingsScreen(settings, {}, links) }

    @Test
    fun einstellungenEnde() {
        if (look != "gross") return // sonst passt die Seite ganz auf das Bild
        show("einstellungen-ende", scrollTo = "Über Regu") { SettingsScreen(settings, {}, links) }
    }

    @Test
    fun automatischSichern() = show("automatisch-sichern", open = "Automatisch sichern") {
        SettingsScreen(settings.copy(auto = AutoBackupState("Dokumente", settings.today)), {}, links)
    }

    @Test
    fun automatischSichernFehler() = show("automatisch-fehler", open = "Automatisch sichern") {
        SettingsScreen(settings.copy(auto = AutoBackupState("Dokumente", settings.today, failed = true)), {}, links)
    }

    private fun paused(vararg pauses: Pause) = settings.copy(settings = UserSettings(pauses = pauses.toList()))

    @Test
    fun pauseGeplant() = show("einstellungen-pause") {
        SettingsScreen(paused(Pause(settings.today.plusDays(8), settings.today.plusDays(22))), {}, links)
    }

    @Test
    fun tagesbeginn() = show("tagesbeginn", open = "Neuer Tag beginnt") { SettingsScreen(settings, {}, links) }

    @Test
    fun farbe() = show("farbe", open = "Farbe der App") { SettingsScreen(settings, {}, links) }

    @Test
    fun kategorien() = show("kategorien") { CategoriesScreen(categories, {}, {}, {}) }

    @Test
    fun ueberRegu() = show("ueber-regu") { AboutScreen("0.1.0 (1)", {}, {}) }

    @Test
    fun testmodus() = show("testmodus", scrollTo = "Neu befüllen") {
        SettingsScreen(settings.copy(testMode = TestModeState(on = true), auto = AutoBackupState("Dokumente", settings.today)), {}, links)
    }

    @Test
    fun heuteIst() = show("heute-ist", open = "Heute ist") {
        SettingsScreen(settings.copy(today = settings.today.plusDays(7), testMode = TestModeState(on = true, daysAhead = 7)), {}, links)
    }

    @Test
    fun neuBefuellen() = show("neu-befuellen", open = "Neu befüllen") {
        SettingsScreen(settings.copy(taskCount = 24, testMode = TestModeState(on = true)), {}, links)
    }
}
