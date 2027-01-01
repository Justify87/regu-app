package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.LAST_DAY
import io.github.justify87.regu.core.domain.LAST_ORDINAL
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.TaskRecord
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

/** Eine Aufgabe, die an [lastDone] erledigt wurde und danach im Takt weiterläuft. */
internal fun record(title: String, intervalDays: Int, lastDone: LocalDate, category: String? = null) =
    lastDone.plusDays(intervalDays.toLong()).let { due ->
        TaskRecord(title, Recurrence.ofDays(intervalDays, due), category, due, listOf(lastDone))
    }

internal fun input(title: String, intervalDays: Int, dueOn: LocalDate, category: String? = null) =
    TaskInput(title, Recurrence.ofDays(intervalDays, dueOn), category)

/** Jede Art von Regel einmal, mit den größten und kleinsten Werten. */
internal fun allKindsOfRules(start: LocalDate) = listOf(
    Recurrence(start, RepeatUnit.DAY, 999),
    Recurrence(start, RepeatUnit.DAY, weekdays = DayOfWeek.entries.take(5).toSet()),
    Recurrence(start, RepeatUnit.WEEK, 2, setOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY), months = setOf(Month.JANUARY, Month.DECEMBER)),
    Recurrence(start, RepeatUnit.MONTH, monthDays = setOf(1, 15, LAST_DAY), until = start.plusYears(1), counted = true),
    Recurrence(start, RepeatUnit.MONTH, 3, setOf(DayOfWeek.FRIDAY), ordinal = LAST_ORDINAL),
    Recurrence(start, RepeatUnit.YEAR, monthDays = setOf(29), months = setOf(Month.FEBRUARY)),
)
