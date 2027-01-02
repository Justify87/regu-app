package io.github.justify87.regu.core.domain

import io.github.justify87.regu.core.domain.RepeatUnit.DAY
import io.github.justify87.regu.core.domain.RepeatUnit.MONTH
import io.github.justify87.regu.core.domain.RepeatUnit.WEEK
import io.github.justify87.regu.core.domain.RepeatUnit.YEAR
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

/** Ein Alltag mit 24 Aufgaben für den Testmodus. Alle Tage zählen ab [today], darum ist immer jede Farbe und jeder Fall dabei. */
fun sampleTasks(today: LocalDate, german: Boolean): BackupContent.Tasks = Samples(today, german).run {
    BackupContent.Tasks(late() + dueToday() + soon() + later() + special(), looks = looks())
}

/** Wie viele Tage nach dem Termin erledigt wurde, der jüngste zuerst. Negativ heißt vorzeitig. */
private val Punctual = listOf(0)
private val Sloppy = listOf(1, 0, 3, -1, 0, 2, 5, 0, -2, 1)

private class Samples(private val today: LocalDate, private val german: Boolean) {
    private fun text(de: String, en: String) = if (german) de else en

    private val household = text("Haushalt", "Household")
    private val garden = text("Garten", "Garden")
    private val health = text("Gesundheit", "Health")
    private val vehicles = text("Auto und Rad", "Car and bike")

    fun looks() = mapOf(
        household to CategoryLook(IconChoice("Besen"), CategoryColor.BLUE),
        garden to CategoryLook(IconChoice("Blume"), CategoryColor.GREEN),
        health to CategoryLook(IconChoice("Herz"), CategoryColor.PINK),
    )

    fun late() = listOf(
        task(text("Bad putzen", "Clean the bathroom"), weekly(today.minusDays(4)), household, "Badewanne", times = 52, habit = Sloppy),
        task(text("Blumen gießen", "Water the plants"), everyDays(3, today.minusDays(1)), garden, "Gießkanne", times = 20),
        task(text("Katzenklo", "Litter box"), everyDays(1, today.minusDays(3)), icon = "Katze", times = 30),
        task(text("Wasserfilter wechseln", "Change the water filter"), everyMonths(1, today.minusDays(5)), household, times = 6, habit = Sloppy),
        task(
            text("Rauchmelder testen", "Test the smoke alarms"), yearly(today.minusDays(7)), icon = "Rauchmelder", times = 2,
            note = text("Flur, Schlafzimmer, Kinderzimmer", "Hallway, bedroom, kids' room"),
        ),
    )

    fun dueToday() = listOf(
        task(
            text("Müll rausbringen", "Take out the trash"), weekly(today), household, "Müll", times = 12,
            note = text("Tonne steht hinter der Garage", "The bin is behind the garage"),
        ),
        task(text("Vitamin D", "Vitamin D"), everyDays(1, today), health, "Tablette", times = 40),
        task(
            text("Staubsaugen", "Vacuum"), Recurrence(today, WEEK, weekdays = setOf(today.dayOfWeek, today.plusDays(3).dayOfWeek)),
            household, "Staubsauger", times = 16, habit = listOf(0, 1, 0, 0, 2),
        ),
        task(text("Fahrradkette ölen", "Oil the bike chain"), weekly(today, every = 4), vehicles, "Fahrrad"),
        task(text("Spülmaschine ausräumen", "Empty the dishwasher"), everyDays(1, today.plusDays(1)), household, times = 25),
    )

    fun soon() = listOf(
        task(text("Bettwäsche wechseln", "Change the bed linen"), weekly(today.plusDays(2), every = 2), household, "Bett", times = 10, habit = Sloppy),
        // An Werktagen heute schon erledigt, sonst am Montag dran.
        task(text("Lüften", "Air the rooms"), inPattern(Recurrence(today, DAY, weekdays = DayOfWeek.entries.take(5).toSet()), after = today), times = 20),
        task(text("Handtücher wechseln", "Change the towels"), everyDays(4, today.plusDays(3)), household, times = 15, habit = listOf(0, 1, 0, -1)),
        task(
            text("Wocheneinkauf", "Weekly shopping"), inPattern(Recurrence(today, WEEK, weekdays = setOf(DayOfWeek.SATURDAY))),
            icon = "Einkaufswagen", times = 12,
        ),
        task(text("Auto waschen", "Wash the car"), weekly(today.plusDays(4), every = 2), vehicles, "Autowäsche", times = 5, habit = listOf(-3, 0, 1)),
    )

    fun later() = listOf(
        task(text("Zählerstand ablesen", "Read the meter"), inPattern(Recurrence(today, MONTH, monthDays = setOf(LAST_DAY))), times = 6),
        task(
            text("Stammtisch", "Meet-up with friends"),
            inPattern(Recurrence(today, MONTH, weekdays = setOf(DayOfWeek.TUESDAY), ordinal = 2)), icon = "Freunde", times = 5,
        ),
        task(
            text("Reifen wechseln", "Swap the tyres"),
            inPattern(Recurrence(today, YEAR, monthDays = setOf(15), months = setOf(Month.APRIL, Month.OCTOBER))), vehicles, "Reifen", times = 4, habit = Sloppy,
        ),
        task(
            text("Rasen mähen", "Mow the lawn"),
            inPattern(Recurrence(today, WEEK, weekdays = setOf(DayOfWeek.FRIDAY), months = (Month.APRIL..Month.OCTOBER).toMonths())),
            garden, "Rasenmäher", times = 15, habit = listOf(0, 2, 1),
        ),
        task(
            text("Zahnarzt", "Dentist"), everyMonths(6, today.plusDays(80)), health, "Zahn", times = 3, habit = listOf(4, 9, 0),
            note = text(
                "Termin rechtzeitig ausmachen, vormittags ist es am ruhigsten. Versichertenkarte und Bonusheft mitnehmen. " +
                    "Beim letzten Mal ging es um die Füllung oben links: nachfragen, ob sie noch hält.",
                "Book early, mornings are the quietest. Bring the insurance card. " +
                    "Last time it was about the filling at the top left: ask whether it still holds.",
            ),
        ),
        task(text("Heizung warten lassen", "Have the heating serviced"), yearly(today.plusDays(150)), household, "Heizung", times = 2, habit = listOf(6, -4)),
    )

    fun special(): List<TaskRecord> {
        val exercises = everyDays(2, today.plusDays(1))
        val medicine = Recurrence(today.minusDays(20), DAY, until = today.minusDays(11))
        return listOf(
            // Vier von zehn Malen sind geschafft.
            task(text("Rückenübungen", "Back exercises"), exercises.copy(until = exercises.start.plusDays(2 * 5), counted = true), health, "Yoga", times = 4),
            TaskRecord(
                text("Medikament nehmen", "Take the medicine"), medicine, health, dueOn = null, history = medicine.from(medicine.start).toList().reversed(),
                icon = IconChoice("Tablette"),
            ),
            task(
                text(
                    "Balkonmöbel abwischen, Kissen ausklopfen und die Blumenkästen am Geländer auf lose Schrauben prüfen",
                    "Wipe down the balcony furniture, beat the cushions and check the flower boxes on the railing for loose screws",
                ),
                everyDays(10, today), times = 3,
            ),
        )
    }

    private fun weekly(due: LocalDate, every: Int = 1) = Recurrence(due, WEEK, every, weekdays = setOf(due.dayOfWeek))

    private fun everyDays(every: Int, due: LocalDate) = Recurrence(due, DAY, every)

    private fun everyMonths(every: Int, due: LocalDate) = Recurrence(due, MONTH, every, monthDays = setOf(due.dayOfMonth))

    private fun yearly(due: LocalDate) = Recurrence(due, YEAR, monthDays = setOf(due.dayOfMonth), months = setOf(due.month))

    /** Beginnt am ersten passenden Tag nach [after]. */
    private fun inPattern(rule: Recurrence, after: LocalDate = today.minusDays(1)) = rule.copy(start = after.plusDays(1)).anchored()

    /** [rule] beginnt am offenen Termin. Davor liegen [times] erledigte Termine, der Beginn rückt auf den ältesten. */
    private fun task(
        title: String,
        rule: Recurrence,
        category: String? = null,
        icon: String? = null,
        times: Int = 0,
        habit: List<Int> = Punctual,
        note: String? = null,
    ): TaskRecord {
        val due = rule.start
        val terms = generateSequence(rule.previous(due)) { rule.previous(it) }.take(times).toList()
        // Erledigt wird immer vor dem nächsten Termin und nie in der Zukunft.
        val history = terms.mapIndexed { index, term ->
            val next = if (index == 0) due else terms[index - 1]
            minOf(term.plusDays(habit[index % habit.size].toLong()), next.minusDays(1), today)
        }.distinct()
        return TaskRecord(title, rule.copy(start = terms.lastOrNull() ?: due), category, due, history, note, icon?.let { IconChoice(it) })
    }
}

private fun ClosedRange<Month>.toMonths(): Set<Month> = Month.entries.filter { it in this }.toSet()
