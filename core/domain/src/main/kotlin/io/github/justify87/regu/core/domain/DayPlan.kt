package io.github.justify87.regu.core.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Eine Registerkarte. Ohne [day] ist es "Später": alles, was erst nach den gezeigten Tagen fällig ist. */
data class PlannedDay(val day: LocalDate?, val tasks: List<PlannedTask>)

enum class Mark {
    OPEN,
    DONE,

    /** Nur ein Ausblick auf einen späteren Termin: Vorher ist noch ein anderer dran. */
    PREVIEW,
}

/** [urgency] gibt es nur für heute Offenes. An anderen Tagen ist noch nichts dringend. */
data class PlannedTask(val task: Task, val mark: Mark, val urgency: Urgency? = null)

/**
 * Verteilt die Aufgaben auf heute, die nächsten [daysAhead] Tage und "Später".
 * Überfälliges steht bei heute, heute Erledigtes dort am Ende. Kommt eine Aufgabe in den nächsten Tagen
 * mehrmals dran, steht sie an jedem dieser Tage.
 */
fun List<Task>.planFrom(today: LocalDate, daysAhead: Int): List<PlannedDay> {
    val ranked = rankedOn(today)
    val (done, open) = ranked.partition { it.task.isDoneOn(today) }
    val now = open.filter { it.task.dueOn <= today }.map { PlannedTask(it.task, Mark.OPEN, it.urgency) } +
        done.map { PlannedTask(it.task, Mark.DONE) }
    val next = (1L..daysAhead).map { offset ->
        val day = today.plusDays(offset)
        PlannedDay(day, ranked.filter { it.task.comesUpOn(day, today) }.map { it.task.plannedOn(day, today) })
    }
    val later = ranked.map { it.task }
        .filter { it.dueOn > today.plusDays(daysAhead.toLong()) }
        .sortedBy { it.dueOn }
        .map { it.plannedOn(it.dueOn, today) }
    return listOf(PlannedDay(today, now)) + next + PlannedDay(null, later)
}

/** Geht davon aus, dass Offenes heute erledigt wird. */
private fun Task.comesUpOn(day: LocalDate, today: LocalDate): Boolean {
    val distance = ChronoUnit.DAYS.between(maxOf(dueOn, today), day)
    return distance >= 0 && distance % intervalDays == 0L
}

/** Vorziehen geht nur beim nächsten Termin, und nur einmal am Tag. */
private fun Task.plannedOn(day: LocalDate, today: LocalDate) =
    PlannedTask(this, if (day == dueOn && !isDoneOn(today)) Mark.OPEN else Mark.PREVIEW)
