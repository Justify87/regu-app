package io.github.justify87.regu.core.domain

import java.time.LocalDate

/** Eine Registerkarte. Ohne [day] ist es "Später": alles, was erst nach den gezeigten Tagen fällig ist. */
data class PlannedDay(val day: LocalDate?, val tasks: List<PlannedTask>)

enum class Mark {
    OPEN,
    DONE,

    /** Nur ein Ausblick auf einen späteren Termin: Vorher ist noch ein anderer dran. */
    PREVIEW,

    /** Die Wiederholung ist zu Ende und alles erledigt. */
    ENDED,
}

/**
 * [urgency] und [missed] gibt es nur für heute Offenes. An anderen Tagen ist noch nichts dringend.
 * [paused]: Gerade ist Pause, Offenes zeigt weder Farbe noch Zähler.
 */
data class PlannedTask(val task: Task, val mark: Mark, val urgency: Urgency? = null, val missed: Int = 0, val paused: Boolean = false)

/**
 * Verteilt die Aufgaben auf heute, die nächsten [daysAhead] Tage und "Später".
 * Überfälliges steht bei heute, heute Erledigtes dort am Ende oder ohne [showDone] gar nicht. Kommt eine Aufgabe in den nächsten Tagen
 * mehrmals dran, steht sie an jedem dieser Tage. Beendetes steht ganz am Ende von "Später", damit es auffindbar bleibt.
 * Termine aus vergangenen [pauses] stehen dort, wohin [dueAfter] sie schiebt.
 */
fun List<Task>.planFrom(
    today: LocalDate,
    daysAhead: Int,
    showDone: Boolean = true,
    fixedDays: Boolean = false,
    pauses: List<Pause> = emptyList(),
): List<PlannedDay> {
    val ranked = map { it.afterPauses(pauses, today) }.rankedOn(today, fixedDays, pauses)
    val (done, open) = ranked.partition { it.task.isDoneOn(today) }
    val now = open.filter { it.task.dueOn != null && it.task.dueOn <= today }
        .map { PlannedTask(it.task, Mark.OPEN, it.urgency, it.task.missedOn(today, pauses)) } +
        done.filter { showDone }.map { PlannedTask(it.task, Mark.DONE) }
    val next = (1L..daysAhead).map { offset ->
        val day = today.plusDays(offset)
        PlannedDay(day, ranked.filter { it.task.comesUpOn(day) }.map { it.task.plannedOn(day, today) })
    }
    val last = today.plusDays(daysAhead.toLong())
    val later = ranked.map { it.task }.tasksAfter(last).map { (day, task) -> task.plannedOn(day, today) }
    val ended = open.filter { it.task.dueOn == null }.map { PlannedTask(it.task, Mark.ENDED) }
    val days = listOf(PlannedDay(today, now)) + next + PlannedDay(null, later + ended)
    if (pauses.none { today in it }) return days
    return days.map { day -> day.copy(tasks = day.tasks.map { it.copy(missed = 0, paused = true) }) }
}

private fun List<Task>.tasksAfter(day: LocalDate): List<Pair<LocalDate, Task>> =
    mapNotNull { task -> task.dueOn?.takeIf { it > day }?.let { it to task } }.sortedBy { it.first }

/** Überfälliges steht schon bei heute, seine nächsten Termine folgen dem festen Takt. */
private fun Task.comesUpOn(day: LocalDate): Boolean = dueOn != null && (day == dueOn || day > dueOn && rule.isOn(day))

/** Vorziehen geht nur beim nächsten Termin, und nur einmal am Tag. */
private fun Task.plannedOn(day: LocalDate, today: LocalDate) =
    PlannedTask(this, if (day == dueOn && !isDoneOn(today)) Mark.OPEN else Mark.PREVIEW)
