package io.github.justify87.regu.feature.tasks.edit

import io.github.justify87.regu.core.domain.RepeatUnit.DAY
import io.github.justify87.regu.core.domain.RepeatUnit.MONTH
import io.github.justify87.regu.core.domain.RepeatUnit.WEEK
import io.github.justify87.regu.core.domain.RepeatUnit.YEAR
import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NameRhythmTest {
    private fun check(title: String, rest: String, rhythm: NameRhythm) =
        assertEquals(title, HeardRhythm(rhythm, rest), hearRhythm(title))

    @Test
    fun `Wochentage im Namen werden erkannt und herausgenommen`() {
        check("Pflanzen gießen sonntags", "Pflanzen gießen", NameRhythm(WEEK, weekdays = setOf(SUNDAY)))
        check("Jeden Sonntag Pflanzen gießen", "Pflanzen gießen", NameRhythm(WEEK, weekdays = setOf(SUNDAY)))
        check("Müll dienstags und donnerstags rausbringen", "Müll rausbringen", NameRhythm(WEEK, weekdays = setOf(TUESDAY, THURSDAY)))
        check("Küche wischen werktags", "Küche wischen", NameRhythm(WEEK, weekdays = DayOfWeek.entries.take(5).toSet()))
        check("sport 2 mal die Woche", "Sport", NameRhythm(WEEK, weekdays = setOf(MONDAY, THURSDAY)))
        check("Water plants every Sunday", "Water plants", NameRhythm(WEEK, weekdays = setOf(SUNDAY)))
        check("Gym twice a week", "Gym", NameRhythm(WEEK, weekdays = setOf(MONDAY, THURSDAY)))
    }

    @Test
    fun `Abstaende im Namen werden erkannt und herausgenommen`() {
        check("Bad putzen alle 2 Wochen", "Bad putzen", NameRhythm(WEEK, 2))
        check("Bad putzen jede zweite Woche", "Bad putzen", NameRhythm(WEEK, 2))
        check("Alle drei Monate Filter tauschen", "Filter tauschen", NameRhythm(MONTH, 3))
        check("Tabletten nehmen täglich", "Tabletten nehmen", NameRhythm(DAY))
        check("Steuer jedes Jahr", "Steuer", NameRhythm(YEAR))
        check("Laundry every other week", "Laundry", NameRhythm(WEEK, 2))
        check("Alle 2 Wochen sonntags baden", "Baden", NameRhythm(WEEK, 2, setOf(SUNDAY)))
    }

    @Test
    fun `Tageszeiten und mehrdeutige Tage bleiben im Namen stehen`() {
        val sunday = NameRhythm(WEEK, weekdays = setOf(SUNDAY))
        check("Pflanzen gießen Sonntagvormittag", "Pflanzen gießen Sonntagvormittag", sunday)
        check("Pflanzen jeden Sonntag um 9 gießen", "Pflanzen jeden Sonntag um 9 gießen", sunday)
        check("Water plants every Sunday morning", "Water plants every Sunday morning", sunday)
        check("Bericht für Freitag", "Bericht für Freitag", NameRhythm(WEEK, weekdays = setOf(FRIDAY)))
    }

    @Test
    fun `aehnliche Woerter zaehlen nicht`() {
        for (title in listOf("Sonntagsbraten planen", "Montag-Runde", "Tagesschau", "Wochenplan", "Fenster putzen", "")) {
            assertNull(title, hearRhythm(title))
        }
    }

    @Test
    fun `haeufige Aufgaben haben einen ueblichen Abstand, alles andere ist jede Woche`() {
        assertEquals(NameRhythm(MONTH, 3), usualRhythm("Fenster putzen"))
        assertEquals(NameRhythm(YEAR), usualRhythm("Steuererklärung"))
        assertEquals(NameRhythm(WEEK), usualRhythm("Pflanzen gießen"))
    }
}
