package io.github.justify87.regu

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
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

    @Test
    fun `eine gespeicherte Aufgabe wird abgehakt und wieder zurueckgenommen`() {
        app.waitUntilExactlyOneExists(hasText("Noch keine Aufgaben", substring = true), 10_000)

        app.onNodeWithContentDescription("Neue Aufgabe").performClick()
        waitFor("Gestern")
        app.onNode(hasSetTextAction() and hasText("Was ist zu tun?")).performTextInput("  Staub wischen ")
        app.onNode(hasSetTextAction() and hasText("Alle")).performTextReplacement("1")
        app.onNodeWithText("Gestern").performScrollTo().performClick()
        app.onNodeWithText("Speichern").performScrollTo().performClick()

        waitFor("1 heute fällig")
        waitFor("Staub wischen")

        app.onNodeWithContentDescription("Staub wischen erledigen").performClick()
        waitFor("morgen fällig · jeden Tag")
        waitFor("Nichts überfällig")

        app.onNodeWithText("Rückgängig").performClick()
        waitFor("heute fällig · jeden Tag")

        // Derselbe Weg ohne den Hinweis: Haken noch einmal antippen.
        app.onNodeWithContentDescription("Staub wischen erledigen").performClick()
        waitFor("morgen fällig · jeden Tag")
        app.onNodeWithContentDescription("Staub wischen ist heute erledigt").performClick()
        waitFor("heute fällig · jeden Tag")

        app.onNodeWithText("Staub wischen").performClick()
        waitFor("Verlauf")

        app.onNodeWithContentDescription("Bearbeiten").performClick()
        waitFor("Name (freiwillig)")
        app.onNode(hasSetTextAction() and hasText("Name (freiwillig)")).performScrollTo().performTextInput("Haushalt")
        app.onNodeWithText("Speichern").performScrollTo().performClick()
        waitFor("jeden Tag · Haushalt")

        app.onNodeWithContentDescription("Löschen").performClick()
        waitFor("Staub wischen gelöscht")
        app.onNodeWithText("Rückgängig").performClick()
        waitFor("Haushalt")
        app.onNodeWithText("Haushalt").performClick()
        waitFor("Staub wischen")
    }

    @Test
    @Config(qualifiers = "en-w480dp-h1056dp-xxhdpi")
    fun `auf einem englischen Handy ist die App englisch`() {
        app.waitUntilExactlyOneExists(hasText("No tasks yet", substring = true), 10_000)
    }
}
