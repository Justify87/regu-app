package io.github.justify87.regu

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Pause und Tagesbeginn in der echten App. Gerechnet wird in `:core:domain`, dort stehen die Fälle nach der Pause. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "de-w480dp-h1056dp-xxhdpi")
class PauseTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    private fun inWeeks(weeks: Long) = LocalDate.now().let { today ->
        val day = today.plusWeeks(weeks)
        day.format(DateTimeFormatter.ofPattern(if (day.year == today.year) "EEEE, d. MMMM" else "EEEE, d. MMMM yyyy", Locale.GERMAN))
    }

    @Test
    fun `Pause einschalten, abhaken, verlaengern und beenden`() {
        app.newTask("Bad putzen")
        app.startDaysAgo(5)
        app.add()
        app.see("1-mal verpasst")

        app.openSettings()
        app.see("Keine")
        app.tap("Urlaub oder Pause")
        app.see("Ab heute")
        app.see("14 Tage Pause")
        app.tap("Pause starten")
        app.dontSee("Pause starten")
        app.see("Aussehen")
        app.see("Weiter am ${inWeeks(2)}")
        app.tap("Zurück")
        app.see("Pause, weiter am ${inWeeks(2)}")
        app.dontSee("1-mal verpasst")

        app.tap("Bad putzen erledigen")
        app.see("Bad putzen ist heute erledigt")
        app.tap("Rückgängig")
        app.see("Bad putzen erledigen")

        app.tap("Pause, weiter am ${inWeeks(2)}")
        app.tap("3 Wochen")
        app.see("21 Tage Pause")
        app.see("Weiter am ${inWeeks(3)}")
        app.tap("Zurück")
        app.see("Pause, weiter am ${inWeeks(3)}")

        app.tap("Pause, weiter am ${inWeeks(3)}")
        app.tap("Pause jetzt beenden")
        app.see("1-mal verpasst")
        app.dontSee("Pause, weiter am ${inWeeks(3)}")
    }

    @Test
    fun `der Tagesbeginn laesst sich waehlen`() {
        app.openSettings()
        app.see("Um Mitternacht")
        app.tap("Neuer Tag beginnt")
        app.tap("Um 4 Uhr")
        app.dontSee("Schließen")
        app.see("Um 4 Uhr")
    }
}
