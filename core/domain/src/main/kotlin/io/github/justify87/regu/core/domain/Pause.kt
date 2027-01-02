package io.github.justify87.regu.core.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Urlaub oder Auszeit. Ihre Tage zählen nicht als Verspätung. An [until] geht es weiter, dieser Tag gehört nicht mehr dazu. */
data class Pause(val from: LocalDate, val until: LocalDate) {
    init {
        require(until > from) { "Ende $until nicht nach Beginn $from" }
    }

    operator fun contains(day: LocalDate): Boolean = day >= from && day < until

    /** So viele Tage nach [after] bis einschließlich [to] liegen in der Pause. */
    fun daysWithin(after: LocalDate, to: LocalDate): Long =
        ChronoUnit.DAYS.between(maxOf(from, after.plusDays(1)), minOf(until, to.plusDays(1))).coerceAtLeast(0)
}

/** Was wöchentlich oder öfter dran ist, wartet nach einer Pause auf seinen nächsten Termin. Selteneres ist sofort dran. */
private const val OFTEN = 7

/**
 * Der nächste Termin, wie er an [today] gilt. Fiel er in eine vergangene Pause, rückt er hinter sie.
 * Gespeichert bleibt der alte: So stimmt auch das Zurücknehmen, und eine geänderte Pause wirkt sofort.
 */
fun Recurrence.dueAfter(pauses: List<Pause>, due: LocalDate, today: LocalDate): LocalDate =
    pauses.filter { it.until <= today }.sortedBy { it.from }.fold(due) { day, pause ->
        when {
            day !in pause -> day
            averageDays <= OFTEN -> next(pause.until.minusDays(1)) ?: pause.until // Der letzte Termin soll nicht verschwinden.
            else -> pause.until
        }
    }

fun Task.afterPauses(pauses: List<Pause>, today: LocalDate): Task = copy(dueOn = dueOn?.let { rule.dueAfter(pauses, it, today) })

/** Die laufende oder geplante Pause. Mehr als eine gibt es nie, vergangene zählen nicht. */
fun UserSettings.openPause(today: LocalDate): Pause? = pauses.find { it.until > today }

/** Setzt die offene Pause, ohne [pause] endet sie heute. Vergangene bleiben, sonst wäre danach doch alles überfällig. */
fun UserSettings.withPause(pause: Pause?, today: LocalDate): UserSettings {
    val ended = openPause(today)?.takeIf { it.from < today }?.copy(until = today)
    return copy(pauses = pauses.filter { it.until <= today } + listOfNotNull(pause ?: ended))
}
