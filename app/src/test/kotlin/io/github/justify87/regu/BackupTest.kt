package io.github.justify87.regu

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performScrollTo
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Die Wege rund um die Sicherung. Androids Dateiauswahl ist hier nur gespielt, die echte prüft der Ablauf im Emulator. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xxhdpi")
class BackupTest {
    @get:Rule(order = 0) val folder = TemporaryFolder()
    @get:Rule(order = 1) val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun `Hinzufuegen verdoppelt, Ersetzen stellt genau den Stand der Datei her`() {
        val file = folder.newFile("regu.json")
        app.addTask("Bad putzen")
        app.addTask("Fenster putzen")
        app.openSettings()
        app.tapAndChoose("Jetzt sichern", file)
        app.see("2 Aufgaben gesichert")
        app.dontSee("2 Aufgaben gesichert") // Der Hinweis liegt kurz über dem nächsten Knopf.

        app.tapAndChoose("Sicherung einspielen", file)
        app.seePart("In der App sind schon 2 Aufgaben")
        app.tap("Hinzufügen")
        app.dontSee("Hinzufügen")
        app.see("2 Aufgaben eingespielt")
        app.dontSee("2 Aufgaben eingespielt")
        app.tapAndChoose("Sicherung einspielen", file)
        app.seePart("In der App sind schon 4 Aufgaben")
        app.tap("Ersetzen")
        app.dontSee("Ersetzen")
        app.tap("Zurück")
        app.see("Neue Aufgabe")
        app.waitUntil(10_000) { app.onAllNodesWithText("Bad putzen").fetchSemanticsNodes().size == 1 }
        assertEquals(1, app.onAllNodes(hasText("Fenster putzen")).fetchSemanticsNodes().size)
    }

    @Test
    fun `ein unerreichbarer Ordner wird in der Liste einmal gemeldet und steht in den Einstellungen`() {
        app.addTask("Bad putzen")
        app.openSettings()
        app.tap("Automatisch sichern")
        app.tapAndChoose("Ordner wählen", Uri.parse("content://gibt.es.nicht/tree/weg"))
        app.see("Hat nicht geklappt")
        app.tap("Zurück")
        app.see("Automatisch sichern hat nicht geklappt.")
        app.tap("Ansehen")
        app.see("Hat nicht geklappt")
        app.tap("Zurück")
        app.see("Neue Aufgabe")
        app.mainClock.advanceTimeBy(2_000) // länger nicht: Nach 10 s verschwindet sie ohnehin (L036)
        assertEquals(0, app.onAllNodesWithText("Automatisch sichern hat nicht geklappt.").fetchSemanticsNodes().size)
        app.openSettings()
        app.tap("Automatisch sichern")
        app.seePart("Der Ordner ist nicht erreichbar")
        app.tap("Ausschalten")
        app.dontSee("Ausschalten")
        app.see("Aus")
    }

    private fun App.tapAndChoose(name: String, file: File) = tapAndChoose(name, Uri.fromFile(file))

    private fun App.tapAndChoose(name: String, file: Uri) {
        see(name)
        onNode(hasText(name)).performScrollTo()
        tap(name)
        waitForIdle()
        runOnUiThread {
            val shadow = shadowOf(activity)
            val asked = shadow.nextStartedActivityForResult.intent
            shadow.receiveResult(asked, Activity.RESULT_OK, Intent().setData(file))
        }
    }
}
