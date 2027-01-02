package io.github.justify87.regu.core.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Urgency(val elapsedDays: Long, val intervalDays: Int) {
    val ratio: Double get() = elapsedDays.toDouble() / intervalDays

    /** Negativ: noch so viele Tage Zeit. 0: heute fällig. */
    val overdueDays: Long get() = elapsedDays - intervalDays
}

data class RankedTask(val task: Task, val urgency: Urgency)

/** Tage seit dem Beginn des laufenden Rhythmus, ohne die aus [pauses]. Fällig ist die Aufgabe, wenn er einmal herum ist. */
fun Task.urgencyOn(today: LocalDate, pauses: List<Pause> = emptyList()): Urgency {
    val interval = rule.averageDays
    val late = dueOn?.let { ChronoUnit.DAYS.between(it, today) } ?: return Urgency(0, interval)
    val paused = if (late > 0) pauses.sumOf { it.daysWithin(dueOn, today) } else 0
    return Urgency((late - paused + interval).coerceAtLeast(0), interval)
}

/**
 * Wie oft die Aufgabe seit der letzten Erledigung schon fällig war. 0, solange nichts überfällig ist.
 * Wöchentlich: ab dem Tag nach dem Termin einmal, am nächsten Termin zweimal. Termine in [pauses] zählen nicht.
 */
fun Task.missedOn(today: LocalDate, pauses: List<Pause> = emptyList()): Int {
    val due = dueOn?.takeIf { it < today } ?: return 0
    return 1 + rule.from(due.plusDays(1)).takeWhile { it <= today }.count { day -> pauses.none { day in it } }
}

/** Höchste Dringlichkeit zuerst, mit [fixedDays] das am längsten Überfällige. Bei Gleichstand die ältere Aufgabe. */
fun List<Task>.rankedOn(today: LocalDate, fixedDays: Boolean = false, pauses: List<Pause> = emptyList()): List<RankedTask> =
    map { RankedTask(it, it.urgencyOn(today, pauses)) }
        .sortedWith(compareByDescending<RankedTask> { if (fixedDays) it.urgency.overdueDays else 0L }.thenByDescending { it.urgency.ratio }.thenBy { it.task.id })
