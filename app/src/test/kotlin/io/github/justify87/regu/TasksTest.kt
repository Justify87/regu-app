package io.github.justify87.regu

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Die Wege durch Liste, Aufgabenseite und Verlauf in der echten App. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xxhdpi")
class TasksTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test
    fun `Ueberfaelliges steht oben, abgehakt unten und nach Rueckgaengig wieder oben`() {
        // Zuerst eine heute fällige Aufgabe, damit die Reihenfolge nicht zufällig stimmt.
        app.addTask("Fenster putzen")
        app.newTask("Bad putzen")
        app.startDaysAgo(5)
        app.add()
        app.see("1-mal verpasst")
        assertTrue(app.top("Bad putzen") < app.top("Fenster putzen"))

        app.tap("Bad putzen erledigen")
        app.see("Bad putzen ist heute erledigt")
        app.dontSee("1-mal verpasst")
        app.waitUntil(10_000) { app.top("Bad putzen") > app.top("Fenster putzen") }

        app.tap("Rückgängig")
        app.see("1-mal verpasst")
        app.waitUntil(10_000) { app.top("Bad putzen") < app.top("Fenster putzen") }

        // Ohne den Hinweis: Haken noch einmal antippen. Das geht auch beim allerersten Haken.
        app.tap("Bad putzen erledigen")
        app.see("Rückgängig")
        app.tap("Bad putzen ist heute erledigt")
        // Nur kurz warten: Nach 10 Sekunden ginge der Hinweis auch von selbst weg.
        app.waitUntil(2_000) { app.onAllNodesWithText("Rückgängig").fetchSemanticsNodes().isEmpty() }
        app.see("1-mal verpasst")
        app.see("Bad putzen erledigen")
    }

    @Test
    fun `Bearbeiten aendert, nichts Getipptes geht verloren, Loeschen ist umkehrbar, Kategorien filtern`() {
        app.addTask("Fenster putzen")
        app.addTask("B")
        app.tap("B")
        app.see("Verlauf")
        app.type("B", "Blumen gießen")
        app.onNode(hasText("Jeden ", substring = true)).performClick() // der Satz öffnet die Auswahl
        app.tap("Tag")
        app.tap("Jeden Tag")
        app.see("Übernehmen")
        app.onNode(hasSetTextAction() and hasText("1")).performTextReplacement("10")
        app.tap("Übernehmen")
        app.dontSee("Übernehmen")
        app.see("Alle 10 Tage")
        app.chooseNewCategory("Balkon")
        app.tap("Speichern")
        app.dontSee("Speichern")

        // Schließen mit ungespeicherter Änderung fragt nach und behält den Text.
        app.tap("Blumen gießen")
        app.see("Alle 10 Tage")
        app.type("Notiz", "Nicht zu viel")
        app.tap("Schließen")
        app.see("Änderungen verwerfen?")
        app.tap("Weiter bearbeiten")
        app.see("Nicht zu viel")
        app.back()
        app.tap("Verwerfen")
        app.dontSee("Speichern")

        // Ohne Änderung schließt es sofort, und verworfen ist verworfen.
        app.tap("Blumen gießen")
        app.see("Notiz")
        app.tap("Schließen")
        app.dontSee("Speichern")

        app.tap("Blumen gießen")
        app.see("Verlauf")
        app.tap("Mehr")
        app.tap("Löschen")
        app.see("Blumen gießen gelöscht")
        app.dontSee("Blumen gießen")
        app.tap("Rückgängig")
        app.see("Blumen gießen")

        app.tap("Balkon")
        app.dontSee("Fenster putzen")
        app.see("Blumen gießen")
        app.tap("Alle")
        app.see("Fenster putzen")
    }

    @Test
    fun `Nachtragen ergaenzt den Verlauf und ueberschreibt nichts, auch nicht beim Speichern danach`() {
        app.addTask("Bad putzen")
        app.tap("Bad putzen")
        app.tap("Verlauf")
        app.see("Noch nie erledigt")
        app.tap("Tag nachtragen")
        app.pickDay(1)
        app.dontSee("nach 1 Tag")
        app.tap("Tag nachtragen")
        app.pickDay(2)
        app.seePart("nachgetragen")
        app.see("nach 1 Tag")
        app.tap("Rückgängig")
        app.dontSee("nach 1 Tag")

        // Heute nachtragen, danach auf der Seite etwas anderes speichern.
        app.tap("Tag nachtragen")
        app.pickDay(0)
        app.see("nach 1 Tag")
        app.tap("Zurück")
        app.see("Speichern")
        app.onNode(hasText("Jeden ", substring = true)).performClick()
        app.tap("Monat")
        app.tap("Speichern")
        app.dontSee("Speichern")
        app.seePart("Gespeichert: ")
        // Die Liste zeigt den neuen Termin. Der Haken von heute steht weiter unter "Heute".
        app.openDay(today)
        app.see("Bad putzen ist heute erledigt")
        app.tap("Bad putzen")
        app.tap("Verlauf")
        app.see("nach 1 Tag")
    }

    @Test
    fun `Aufgaben stehen an ihrem Tag, Ueberfaelliges zaehlt mit, die Zahl der Tage ist einstellbar`() {
        // Auf der Karte von morgen ist morgen vorgeschlagen. Danach ist sie heute nicht zu sehen.
        app.openDay(dayName(1))
        app.newTask("Fenster putzen")
        app.seePart("Ab morgen, immer am ")
        app.add()
        app.see("Fenster putzen")
        app.openDay(today)
        app.see("Nichts zu tun")

        // Jeden zweiten Tag, der erste Termin war vor 5 Tagen: Termine vor 5, 3 und 1 Tagen, also dreimal.
        app.newTask("Bad putzen")
        app.tap("Tag")
        app.tap("Längerer Abstand")
        app.see("Alle 2 Tage")
        app.startDaysAgo(5)
        app.add()
        app.see("Bad putzen")
        app.see("3-mal verpasst")

        // Der Takt bleibt fest: Nächster Termin ist morgen, nicht zwei Tage nach dem Abhaken.
        app.tap("Bad putzen erledigen")
        app.see("Bad putzen ist heute erledigt")
        app.dontSee("3-mal verpasst")
        app.openDay(dayName(2))
        app.dontSee("Bad putzen")
        app.openDay(dayName(1))
        app.see("Bad putzen")

        // Vorziehen: Fenster putzen schon heute erledigen.
        app.tap("Fenster putzen erledigen")
        app.dontSee("Fenster putzen")
        app.openDay(today)
        app.see("Fenster putzen ist heute erledigt")

        // Nur noch ein Tag im Voraus, "Später" fängt den Rest auf.
        app.openSettings()
        for (left in 4 downTo 1) {
            app.tap("Weniger Tage")
            app.see("$left")
        }
        app.tap("Zurück")
        app.see(dayName(1))
        app.dontSee(dayName(2))
        app.openDay(dayName(1))
        app.see("Bad putzen")
        app.openDay("Später")
        app.dontSee("Bad putzen")
        app.see("Fenster putzen")
    }

    @Test
    fun `Gewaehlte Tage ueberleben jedes Umentscheiden, Monate, Anzahl und Notiz werden gespeichert`() {
        val rule = "Jede Woche am Mo und Do"
        app.newTask("Müll")
        app.type("Notiz", "Gelbe Tonne")
        app.tap("Mo")
        app.tap("Do")
        app.tap("Mehr Möglichkeiten")
        app.seePart(rule)
        app.tap("Zurück")
        app.tap("Monat")
        app.tap("Mitte")
        app.onNode(hasText("Tag …")).performClick() // öffnet die genaue Wahl
        app.see("Jeden Monat am 15.")
        // "Am 1. Freitag": der soundsovielte Wochentag
        app.onNode(hasText("Am ", substring = true) and (hasText("tag", substring = true) or hasText("woch", substring = true))).performClick()
        app.tap("3.")
        app.tap("Di")
        app.see("Jeden Monat am 3. Dienstag")
        app.tap("Übernehmen")
        app.see("3. Di")
        app.tap("Jahr")
        app.tap("Monat")
        app.see("3. Di")

        app.tap("Woche")
        app.tap("Mehr Möglichkeiten")
        app.tap("Ohne Ende")
        app.tap("Nach Anzahl")
        app.onNode(hasSetTextAction()).performTextReplacement("4")
        app.see("$rule, 4-mal")
        app.tap("In allen Monaten")
        listOf("Mai", "Juni", "Juli").forEach { app.tap(it) }
        app.see("$rule, nur Mai bis Jul, 4-mal")
        app.tap("Übernehmen")
        app.seePart("Nur Mai bis Jul")
        app.add()
        app.tap("Müll") // die Liste springt selbst zur richtigen Karte
        app.see("$rule, nur Mai bis Jul, 4-mal")
        app.see("Gelbe Tonne")
    }

    private val today = "Heute (${dayName(0)})"

    private fun dayName(inDays: Long) = LocalDate.now().plusDays(inDays).dayOfWeek.getDisplayName(TextStyle.FULL, Locale.GERMAN)
}
