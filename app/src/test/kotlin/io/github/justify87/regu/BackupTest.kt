package io.github.justify87.regu

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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

        app.tapAndChoose("Sicherung einspielen", file)
        app.seePart("In der App sind schon 2 Aufgaben")
        app.tap("Hinzufügen")
        app.dontSee("Hinzufügen")
        app.tapAndChoose("Sicherung einspielen", file)
        app.seePart("In der App sind schon 4 Aufgaben")
        app.tap("Ersetzen")
        app.dontSee("Ersetzen")
        app.tap("Zurück")
        app.see("Neue Aufgabe")
        app.waitUntil(10_000) { app.onAllNodesWithText("Bad putzen").fetchSemanticsNodes().size == 1 }
        assertEquals(1, app.onAllNodes(hasText("Fenster putzen")).fetchSemanticsNodes().size)
    }

    private fun App.tapAndChoose(name: String, file: File) {
        tap(name)
        waitForIdle()
        runOnUiThread {
            val shadow = shadowOf(activity)
            val asked = shadow.nextStartedActivityForResult.intent
            shadow.receiveResult(asked, Activity.RESULT_OK, Intent().setData(Uri.fromFile(file)))
        }
    }
}
