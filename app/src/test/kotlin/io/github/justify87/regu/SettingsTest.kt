package io.github.justify87.regu

import android.app.UiModeManager
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Einstellungen und Kategorien in der echten App. Dass alles nach dem Beenden noch da ist, prüft `StoredSettingsTest`. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xxhdpi")
class SettingsTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun `Erledigtes ausblenden, Dunkel, Farbe und Namen lesen wirken sofort`() {
        app.addTask("Bad putzen")
        app.tap("Bad putzen erledigen")
        app.see("Bad putzen ist heute erledigt")

        app.openSettings()
        app.tap("Heute Erledigtes zeigen")
        app.tap("Hell oder dunkel")
        app.tap("Dunkel")
        app.dontSee("Schließen")
        app.see("Dunkel")
        app.waitUntil(10_000) { nightMode() == UiModeManager.MODE_NIGHT_YES }
        app.tap("Farbe der App")
        app.tap("Grün")
        app.dontSee("Schließen")
        app.see("Grün")
        app.tap("Tage im Namen erkennen")
        app.waitUntilExactlyOneExists(hasText("Tage im Namen erkennen") and isOff(), 10_000)
        app.tap("Zurück")
        app.see("Nichts zu tun")
        app.dontSee("Bad putzen ist heute erledigt")

        app.addTask("Blumen sonntags")
        app.see("Blumen sonntags") // sonst hieße sie jetzt "Blumen"
    }

    @Test
    fun `Ueber Regu zeigt Version und Lizenz im Wortlaut`() {
        app.openSettings()
        app.onNodeWithText("Über Regu").performScrollTo()
        app.tap("Über Regu")
        app.see("Version")
        app.tap("Schrift Google Sans Flex")
        app.waitUntil(10_000) {
            app.onAllNodes(hasText("Copyright 2015 The Google Sans Flex Authors", substring = true)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun `Kategorien umbenennen, zusammenlegen und entfernen, jeweils mit Rueckgaengig`() {
        app.addTask("Rasen", category = "Garten")
        app.addTask("Hecke", category = "Hof")
        app.openSettings()
        app.see("Garten, Hof")
        app.tap("Kategorien")

        app.tap("Hof")
        app.see("Kategorie ändern")
        app.onNode(hasSetTextAction()).performTextReplacement("garten")
        app.see("Garten gibt es schon. Die beiden werden eine.")
        app.tap("Übernehmen")
        app.see("Hof heißt jetzt Garten")
        app.see("2 Aufgaben")
        app.tap("Rückgängig")
        app.see("Hof")
        app.dontSee("2 Aufgaben")

        app.tap("Garten")
        app.tap("Entfernen, Aufgaben bleiben")
        app.see("Garten entfernt")
        app.dontSee("Garten")
        app.tap("Zurück")
        app.see("Aussehen")
        app.tap("Zurück")
        app.see("Rasen")
        app.tap("Rückgängig") // geht auch in der Liste noch
        app.see("Garten")
    }

    private fun nightMode() = shadowOf(app.activity.getSystemService(UiModeManager::class.java)).applicationNightMode
}
