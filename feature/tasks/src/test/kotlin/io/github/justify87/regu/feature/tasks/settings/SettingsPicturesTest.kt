package io.github.justify87.regu.feature.tasks.settings

import io.github.justify87.regu.core.domain.AutoBackupState
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.feature.tasks.PicturesTest
import java.time.LocalDate
import org.junit.Test

class SettingsPicturesTest(look: String) : PicturesTest(look) {
    private val settings = SettingsUiState.Ready(LocalDate.of(2027, 1, 1), UserSettings(), 3, listOf("Garten", "Haushalt"))
    private val categories = CategoriesUiState.Ready(settings.today, mapOf("Garten" to 1, "Haushalt" to 2), null)
    private val links = SettingsLinks({}, {}, {}, {})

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
    fun pauseNeu() = show("pause-neu", open = "Urlaub oder Pause") { SettingsScreen(settings, {}, links) }

    @Test
    fun pauseLaeuft() = show("pause-laeuft", open = "Urlaub oder Pause") {
        SettingsScreen(paused(Pause(settings.today.minusDays(3), settings.today.plusDays(12))), {}, links)
    }

    @Test
    fun pauseGeplant() = show("pause-geplant") {
        SettingsScreen(paused(Pause(settings.today.plusDays(8), settings.today.plusDays(22))), {}, links)
    }

    @Test
    fun tagesbeginn() = show("tagesbeginn", open = "Neuer Tag beginnt") { SettingsScreen(settings, {}, links) }

    @Test
    fun farbe() = show("farbe", open = "Farbe der App") { SettingsScreen(settings, {}, links) }

    @Test
    fun kategorien() = show("kategorien") { CategoriesScreen(categories, {}, {}) }

    @Test
    fun kategorieAendern() = show("kategorie-aendern", open = "Garten") { CategoriesScreen(categories, {}, {}) }

    @Test
    fun ueberRegu() = show("ueber-regu") { AboutScreen("0.1.0 (1)", {}, {}) }
}
