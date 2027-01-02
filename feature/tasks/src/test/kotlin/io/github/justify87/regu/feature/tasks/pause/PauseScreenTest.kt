package io.github.justify87.regu.feature.tasks.pause

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.justify87.regu.core.designsystem.ReguTheme
import io.github.justify87.regu.core.domain.Pause
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xhdpi")
class PauseScreenTest {
    @get:Rule val page = createComposeRule()

    private val today = LocalDate.of(2027, 1, 6)
    private val done = mutableListOf<PauseAction>()
    private var closed = 0

    private fun open(pause: Pause?) = page.setContent {
        ReguTheme { PauseScreen(PauseUiState.Ready(today, pause), { done += it }, { closed++ }) }
    }

    private fun day(name: String) = page.onNodeWithContentDescription(name)

    private fun tapText(text: String) = page.onNodeWithText(text).performScrollTo().performClick()

    @Test
    fun `erst der erste Tag, dann der letzte, dann starten`() {
        open(null)
        day("Montag, 11. Januar 2027").performClick()
        page.onNodeWithText("Ab Mo 11. Jan").assertExists()
        page.onNodeWithText("14 Tage Pause").assertExists()
        page.onNodeWithContentDescription("Nächster Monat").performClick()
        day("Dienstag, 2. Februar 2027").performClick()
        page.onNodeWithText("23 Tage Pause").assertExists()
        page.onNodeWithText("Weiter am Mittwoch, 3. Februar").assertExists()
        assertTrue("Gilt erst mit dem Hauptknopf", done.isEmpty())
        page.onNodeWithText("Pause planen").performClick()
        assertEquals(listOf<PauseAction>(PauseAction.Set(Pause(LocalDate.of(2027, 1, 11), LocalDate.of(2027, 2, 3)))), done)
        assertEquals(1, closed)
    }

    @Test
    fun `eine laufende behaelt ihren Beginn und aendert sich sofort`() {
        val began = today.minusDays(3)
        open(Pause(began, today.plusDays(4)))
        day("Dienstag, 5. Januar 2027").assertIsNotEnabled()
        day("Mittwoch, 6. Januar 2027").performClick()
        assertEquals(listOf<PauseAction>(PauseAction.Set(Pause(began, today.plusDays(1)))), done)
        assertEquals(0, closed)
        tapText("Pause jetzt beenden")
        assertEquals(PauseAction.Set(null), done.last())
        assertEquals(1, closed)
    }

    @Test
    fun `die Woche beginnt am Montag`() {
        open(null)
        val monday = day("Montag, 11. Januar 2027").getUnclippedBoundsInRoot()
        val sunday = day("Sonntag, 17. Januar 2027").getUnclippedBoundsInRoot()
        assertTrue(monday.left < sunday.left && monday.top == sunday.top)
    }
}
