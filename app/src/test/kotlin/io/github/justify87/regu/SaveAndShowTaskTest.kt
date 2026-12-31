package io.github.justify87.regu

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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
@Config(qualifiers = "w480dp-h1056dp-xxhdpi")
class SaveAndShowTaskTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun `eine gespeicherte Aufgabe wird abgehakt und wieder zurueckgenommen`() {
        app.waitUntilExactlyOneExists(hasText("Noch keine Aufgaben", substring = true), 10_000)

        app.onNode(hasSetTextAction() and hasText("Neue Aufgabe")).performTextInput("  Staub wischen ")
        app.onNode(hasSetTextAction() and hasText("Alle")).performTextReplacement("10")
        app.onNode(hasSetTextAction() and hasText("Zuletzt erledigt", substring = true))
            .performTextReplacement("15")
        app.onNodeWithText("Speichern").performClick()

        app.waitUntilExactlyOneExists(hasText("Staub wischen") and hasText("5 Tage überfällig"), 10_000)

        app.onNodeWithText("Erledigt").performScrollTo().performClick()
        app.waitUntilExactlyOneExists(hasText("in 10 Tagen fällig"), 10_000)

        app.onNodeWithText("Rückgängig").performClick()
        app.waitUntilExactlyOneExists(hasText("5 Tage überfällig"), 10_000)
    }
}
