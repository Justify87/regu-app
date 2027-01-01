package io.github.justify87.regu.core.domain

import java.time.LocalDate

/**
 * Eine wiederkehrende Aufgabe. [lastDone] ist der Tag der jüngsten Erledigung, `null` heißt noch nie.
 * [dueOn] ist der nächste offene Termin. Er folgt einem festen Takt, siehe [nextDue].
 */
data class Task(
    val id: Long,
    val title: String,
    val intervalDays: Int,
    val lastDone: LocalDate?,
    val dueOn: LocalDate,
    val category: String? = null,
) {
    /** Liegt die Erledigung nach einem Zeitzonenwechsel "morgen", zählt sie als heute. */
    fun isDoneOn(today: LocalDate): Boolean = lastDone != null && lastDone >= today
}

/** Was sich an einer Aufgabe eingeben lässt. */
data class TaskInput(
    val title: String,
    val intervalDays: Int,
    val dueOn: LocalDate,
    val category: String? = null,
)

/** Eine Aufgabe mit ihrem ganzen Verlauf, zum Wiederherstellen und für die Sicherung. */
data class TaskRecord(
    val title: String,
    val intervalDays: Int,
    val category: String?,
    val dueOn: LocalDate,
    val history: List<LocalDate>,
)

/** Eine gelöschte Aufgabe. Behält ihre Kennung, damit das Rückgängig nichts verändert. */
data class DeletedTask(val id: Long, val record: TaskRecord)

/** Alle benutzten Kategorien. Eine Kategorie gibt es, solange eine Aufgabe sie trägt. */
fun List<Task>.categories(): List<String> =
    mapNotNull { it.category }.distinct().sortedWith(String.CASE_INSENSITIVE_ORDER)
