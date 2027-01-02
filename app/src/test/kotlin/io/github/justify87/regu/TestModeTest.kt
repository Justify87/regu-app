package io.github.justify87.regu

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Umschalten in der laufenden App. Dass der echte Bestand unberührt bleibt, prüft `TestModeTest` in `:core:data`. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xxhdpi")
class TestModeTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun `Testmodus an und wieder aus`() {
        app.addTask("Eigene Aufgabe")
        app.tap("Eigene Aufgabe erledigen")
        app.see("Rückgängig")

        app.openSettings()
        app.see("Testmodus")
        app.onNodeWithText("Testmodus").performScrollTo()
        app.tap("Testmodus")
        app.see("Ruht im Testmodus")
        app.tap("Zurück")
        app.see("Katzenklo")
        app.dontSee("Eigene Aufgabe ist heute erledigt")
        app.dontSee("Rückgängig")

        app.tap("Testmodus") // die Karte über der Liste
        app.see("Aussehen")
        app.tap("Testmodus")
        app.dontSee("Ruht im Testmodus")
        app.tap("Zurück")
        app.see("Eigene Aufgabe ist heute erledigt")
        app.dontSee("Katzenklo")
    }

    @Test
    fun `eine Woche vorstellen und zurueck`() {
        app.openSettings()
        app.see("Testmodus")
        app.onNodeWithText("Testmodus").performScrollTo().performClick()
        app.see("Echtes Datum")
        app.onNodeWithText("Heute ist").performScrollTo().performClick()
        app.tap("1 Woche weiter")
        app.see("Zurück zum echten Datum")
        app.tap("Schließen")
        app.dontSee("Schließen")
        app.tap("Zurück")
        app.seePart("Testmodus, heute ist")

        app.onNode(hasText("Testmodus, heute ist", substring = true)).performClick()
        app.tap("Heute ist")
        app.tap("Zurück zum echten Datum")
        app.see("Echtes Datum")
        app.tap("Zurück")
        app.see("Testmodus")
    }

    @Test
    fun `mit sehr vielen neu befuellen`() {
        app.openSettings()
        app.see("Testmodus")
        app.onNodeWithText("Testmodus").performScrollTo().performClick()
        app.see("24 Aufgaben")
        app.onNodeWithText("Neu befüllen").performScrollTo().performClick()
        app.tap("Sehr viele")
        app.dontSee("Schließen")
        app.see("500 Aufgaben")
    }
}
