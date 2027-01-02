package io.github.justify87.regu

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Icons in der echten App: wählen, speichern, wiederfinden. Was die Suche findet, prüft `IconSearchTest`. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xxhdpi")
class IconsTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun `Icon fuer eine Aufgabe waehlen, behalten und wieder entfernen`() {
        app.newTask("Bad putzen")
        app.tap("Icon")
        app.see("Passt zum Namen")
        app.onNode(hasSetTextAction()).performTextInput("badewan")
        app.onNode(hasContentDescription("Badewanne")).performClick()
        app.tap("Fertig")
        app.see("Badewanne")
        app.add()

        app.tap("Bad putzen")
        app.tap("Badewanne")
        app.tap("Ohne Icon")
        app.tap("Fertig")
        app.see("Icon")
        app.tap("Speichern")
        app.dontSee("Speichern")
        app.tap("Bad putzen")
        app.see("Icon")
    }

    @Test
    fun `Kategorie bekommt Icon und Farbe, beides ueberlebt das Umbenennen`() {
        app.addTask("Rasen", category = "Garten")
        app.openSettings()
        app.tap("Kategorien")
        app.tap("Garten")
        app.tap("Icon und Farbe")
        app.see("Icon für „Garten“")
        app.onNode(hasSetTextAction()).performTextInput("baum")
        app.onNode(hasContentDescription("Baum")).performClick()
        app.see("Farbe: Grün") // vom Thema
        app.tap("Violett")
        app.see("Farbe: Violett")
        app.tap("Fertig")
        app.see("Baum")
        app.type("Garten", "Hof")
        app.tap("Speichern")
        app.see("Garten heißt jetzt Hof")

        app.tap("Hof")
        app.tap("Icon und Farbe")
        app.see("Farbe: Violett")
    }

    @Test
    fun `der Stil der App gilt ueberall, eine Ausnahme bleibt`() {
        app.newTask("Hund entwurmen")
        app.tap("Icon")
        app.onNode(hasSetTextAction()).performTextInput("hund")
        app.onNode(hasContentDescription("Hund")).performClick()
        app.see("Wie die App: Kräftig")
        app.tap("Fertig")
        app.add()
        app.openSettings()
        app.tap("Stil der Icons")
        app.onNode(hasText("Zweitonig")).performClick()
        app.waitUntil(10_000) { app.onAllNodes(hasText("Zweitonig") and isSelected()).fetchSemanticsNodes().size == 1 }
        app.tap("Zurück")
        app.see("Zweitonig")
        app.tap("Zurück")

        app.tap("Hund entwurmen")
        app.tap("Hund")
        app.see("Wie die App: Zweitonig")
        app.tap("Bunt")
        app.see("Eigener Stil: Bunt. Nochmal antippen: wie die App.")
    }
}
