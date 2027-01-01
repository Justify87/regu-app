package io.github.justify87.regu

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Startet die echte App samt Metro, Navigation und Datenbank. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xxhdpi")
class SaveAndShowTaskTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    private fun waitFor(text: String) = app.waitUntilExactlyOneExists(hasText(text), 10_000)

    private fun waitForButton(name: String) = app.waitUntilExactlyOneExists(hasContentDescription(name), 10_000)

    @Test
    fun `eine gespeicherte Aufgabe wird abgehakt und wieder zurueckgenommen`() {
        app.waitUntilExactlyOneExists(hasText("Noch keine Aufgaben", substring = true), 10_000)

        app.onNodeWithContentDescription("Neue Aufgabe").performClick()
        waitFor("Hinzufügen")
        app.onNodeWithText("Hinzufügen").performClick()
        waitFor("Bitte einen Namen eingeben")
        app.onNode(hasSetTextAction() and hasText("Was ist zu tun?")).performTextInput("  Staub wischen ")
        app.onNodeWithText("Tag").performClick()
        waitFor("Jeden Tag")
        app.onNodeWithText("Hinzufügen").performClick()

        waitFor("Hinzugefügt: heute")
        waitFor("Staub wischen")

        app.onNodeWithContentDescription("Staub wischen erledigen").performClick()
        waitForButton("Staub wischen ist heute erledigt")

        app.onNodeWithText("Rückgängig").performClick()
        waitForButton("Staub wischen erledigen")

        // Derselbe Weg ohne den Hinweis: Haken noch einmal antippen.
        app.onNodeWithContentDescription("Staub wischen erledigen").performClick()
        waitForButton("Staub wischen ist heute erledigt")
        app.onNodeWithContentDescription("Staub wischen ist heute erledigt").performClick()
        waitForButton("Staub wischen erledigen")

        app.onNodeWithText("Staub wischen").performClick()
        waitFor("Verlauf")
        app.onNodeWithText("Verlauf").performClick()
        waitForButton("Tag nachtragen")
        app.onNodeWithContentDescription("Zurück").performClick()

        waitFor("Verlauf")
        app.onNodeWithText("Kategorie").performClick()
        waitFor("Neue Kategorie")
        app.onNodeWithText("Neue Kategorie").performClick()
        waitFor("Name")
        app.onNode(hasSetTextAction() and hasText("Name")).performTextInput("Putzen")
        app.onNodeWithText("Übernehmen").performClick()
        waitFor("Putzen")
        app.onNodeWithText("Speichern").performClick()
        waitFor("Gespeichert")
        waitFor("Putzen")

        app.onNodeWithText("Staub wischen").performClick()
        waitForButton("Mehr")
        app.onNodeWithContentDescription("Mehr").performClick()
        waitFor("Löschen")
        app.onNodeWithText("Löschen").performClick()
        waitFor("Staub wischen gelöscht")
        app.onNodeWithText("Rückgängig").performClick()
        waitFor("Putzen")
        app.onNodeWithText("Putzen").performClick()
        waitFor("Staub wischen")
    }

    @Test
    @Config(qualifiers = "en-w480dp-h1056dp-xxhdpi")
    fun `auf einem englischen Handy ist die App englisch`() {
        app.waitUntilExactlyOneExists(hasText("No tasks yet", substring = true), 10_000)
    }
}
