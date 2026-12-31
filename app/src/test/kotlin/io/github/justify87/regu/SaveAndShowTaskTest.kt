package io.github.justify87.regu

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Startet die echte App samt Metro, Navigation und Datenbank. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SaveAndShowTaskTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun `eine gespeicherte Aufgabe erscheint in der Liste`() {
        app.waitUntilExactlyOneExists(hasText("Noch keine Aufgaben", substring = true), 10_000)

        app.onNode(hasSetTextAction()).performTextInput("  Staub wischen ")
        app.onNodeWithText("Speichern").performClick()

        app.waitUntilExactlyOneExists(hasText("Staub wischen"), 10_000)
    }
}
