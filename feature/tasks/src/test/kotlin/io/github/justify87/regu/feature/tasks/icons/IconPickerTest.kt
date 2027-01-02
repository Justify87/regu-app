package io.github.justify87.regu.feature.tasks.icons

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.justify87.regu.core.designsystem.DrawingStyle
import io.github.justify87.regu.core.designsystem.ReguTheme
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Motifs
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xhdpi")
class IconPickerTest {
    @get:Rule val page = createComposeRule()

    private var icon by mutableStateOf<IconChoice?>(null)
    private var color by mutableStateOf<CategoryColor?>(null)

    private fun open(name: String) = page.setContent {
        ReguTheme { IconPickerPage(name, icon, IconStyle.STRONG, { icon = it }, {}, color, { color = it }) }
    }

    private fun tap(name: String) = page.onAllNodes(hasContentDescription(name)).onFirst().performClick()

    @Test
    fun `Suchen, waehlen, Stil nur hier aendern, zuruecknehmen und entfernen`() {
        open("Bad putzen")
        page.onNodeWithText("Passt zum Namen").assertExists()
        page.onNodeWithContentDescription("Ohne Icon").assertIsSelected()
        page.onNode(hasSetTextAction()).performTextInput("staubsager")
        tap("Staubsauger")
        assertEquals(IconChoice("Staubsauger"), icon)
        page.onNodeWithText("Wie die App: Kräftig").assertExists()

        tap("Klar")
        assertEquals(IconChoice("Staubsauger", IconStyle.CLEAR), icon)
        tap("Klar")
        assertEquals(IconChoice("Staubsauger"), icon)
        page.onNodeWithContentDescription("Zweitonig").assertDoesNotExist() // gibt es davon nicht

        tap("Suche leeren")
        tap("Ohne Icon")
        assertNull(icon)
    }

    @Test
    fun `eine Kategorie bekommt auch eine Farbe, eine Aufgabe nicht`() {
        icon = IconChoice("Besen")
        open("Haushalt")
        page.onNodeWithContentDescription("Rosa").assertDoesNotExist()
        color = CategoryColor.BLUE
        page.waitForIdle()
        page.onAllNodes(hasContentDescription("Rosa")).onLast().performClick()
        assertEquals(CategoryColor.PINK, color)
        page.onNodeWithText("Farbe: Rosa").assertExists()
    }

    @Test
    fun `ohne Treffer gibt es Motive, die fast immer passen`() {
        open("")
        page.onNodeWithText("Auswahl").assertExists()
        page.onNode(hasSetTextAction()).performTextInput("xqzwvk")
        page.onNodeWithText("Nichts zu „xqzwvk“ gefunden").assertExists()
        tap("Stern")
        assertEquals(IconChoice("Stern"), icon)
    }

    @Test
    fun `zu jedem Motiv gibt es in jedem genannten Stil eine Zeichnung`() {
        val drawn = DrawingStyle.entries.associateWith { style ->
            File("../../core/designsystem/src/main/assets/motifs/${style.name.lowercase()}.txt").readLines().map { it.substringBefore('\t') }.toSet()
        }
        for (motif in Motifs.all) for (style in motif.styles) for (plain in listOf(true, false)) {
            assertTrue("${motif.id} $style", motif.id in drawn.getValue(motif.drawing(style, plain)))
        }
        assertEquals(Motifs.all.flatMap { it.styles }.size, (drawn - DrawingStyle.COLORFUL_PLAIN).values.sumOf { it.size })
    }
}
