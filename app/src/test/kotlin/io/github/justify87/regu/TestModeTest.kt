package io.github.justify87.regu

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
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
}
