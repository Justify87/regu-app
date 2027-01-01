package io.github.justify87.regu.feature.tasks.edit

import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.ordinalInMonth
import java.io.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.MonthDay

/** Die Schritte in der Reihenfolge, in der sie erscheinen. Was einmal zu sehen ist, bleibt stehen. */
internal enum class Step { NAME, CATEGORY, START, UNIT, DETAILS }

internal enum class End { NEVER, DATE, COUNT }

/** Alles, was auf der Seite eingegeben ist. Serializable, damit es Drehen und Beenden übersteht. */
internal data class TaskForm(
    val schedule: ScheduleForm,
    val step: Step = Step.NAME,
    val title: String = "",
    val note: String = "",
    val category: String = "",
) : Serializable {
    fun reach(next: Step) = copy(step = maxOf(step, next))

    /** "Weiter" nimmt den Vorschlag, wenn im offenen Schritt nichts gewählt ist. */
    fun advance(): TaskForm = when (step) {
        Step.NAME -> reach(Step.CATEGORY)
        Step.CATEGORY -> reach(Step.START)
        Step.START -> copy(schedule = schedule.copy(picked = true)).reach(Step.UNIT)
        Step.UNIT -> copy(schedule = schedule.withUnit(schedule.unit ?: RepeatUnit.WEEK)).reach(Step.DETAILS)
        Step.DETAILS -> this
    }

    /** Hat sich die Aufgabe inzwischen geändert, etwa durch Nachtragen, gilt ihr neuer Termin. Eingaben bleiben. */
    fun refreshed(before: TaskForm, now: TaskForm) = if (schedule == before.schedule) copy(schedule = now.schedule) else this

    fun differsFrom(other: TaskForm) = copy(step = other.step) != other

    companion object {
        fun of(task: Task, today: LocalDate) = TaskForm(
            schedule = ScheduleForm.of(task, today),
            step = Step.DETAILS,
            title = task.title,
            note = task.note.orEmpty(),
            category = task.category.orEmpty(),
        )
    }
}

/**
 * Die Eingaben zur Wiederholung. Jede Einheit merkt sich ihre Auswahl, auch wenn gerade eine andere gewählt ist.
 * Solange [suggestsWeekday] oder [suggestsMonthDay] gilt, ist der Tag nur ein Vorschlag, der zu [start] passt.
 */
internal data class ScheduleForm(
    val start: LocalDate,
    val picked: Boolean = false,
    val unit: RepeatUnit? = null,
    val every: Int = 1,
    val workdays: Boolean = false,
    val weekdays: Set<DayOfWeek> = setOf(start.dayOfWeek),
    val suggestsWeekday: Boolean = true,
    val monthDays: Set<Int> = setOf(start.dayOfMonth),
    val suggestsMonthDay: Boolean = true,
    /** Im Monat und im Jahr: "am 3. Dienstag" statt "am 15.". */
    val byWeekday: Boolean = false,
    val monthWeekday: NthWeekday = NthWeekday.of(start),
    val yearDay: MonthDay = MonthDay.from(start),
    val yearWeekday: NthWeekday = NthWeekday.of(start),
    val months: Set<Month> = emptySet(),
    val end: End = End.NEVER,
    val until: LocalDate = start.plusMonths(6),
    val count: Int = 10,
) : Serializable {
    /** Selbst Gewähltes bleibt. Was nur dem alten Datum entsprach, folgt dem neuen. */
    fun withStart(day: LocalDate) = copy(
        start = day,
        picked = true,
        weekdays = if (weekdays == setOf(start.dayOfWeek)) setOf(day.dayOfWeek) else weekdays,
        monthDays = if (monthDays == setOf(start.dayOfMonth)) setOf(day.dayOfMonth) else monthDays,
        monthWeekday = if (monthWeekday == NthWeekday.of(start)) NthWeekday.of(day) else monthWeekday,
        yearDay = MonthDay.from(day),
        yearWeekday = NthWeekday.of(day),
        until = if (until < day) day.plusMonths(6) else until,
    )

    fun withUnit(new: RepeatUnit) = if (new == unit) this else copy(unit = new, every = 1, workdays = false)

    fun withEvery(count: Int) = copy(every = count, workdays = false)

    fun toggle(day: DayOfWeek) =
        copy(weekdays = weekdays.toggled(day, replace = suggestsWeekday), suggestsWeekday = false)

    fun toggleMonthDay(day: Int) =
        copy(monthDays = monthDays.toggled(day, replace = suggestsMonthDay), suggestsMonthDay = false)

    /** Alle zwölf sind dasselbe wie keine Einschränkung. */
    fun toggle(month: Month): ScheduleForm {
        val chosen = if (month in months) months - month else months + month
        return copy(months = if (chosen.size == Month.entries.size) emptySet() else chosen)
    }

    /** `null`, solange die Einheit fehlt oder das Ende vor dem ersten Termin liegt. */
    fun rule(): Recurrence? {
        val nth = when {
            !byWeekday -> null
            unit == RepeatUnit.MONTH -> monthWeekday
            unit == RepeatUnit.YEAR -> yearWeekday
            else -> null
        }
        val open = Recurrence(
            start = start,
            unit = unit ?: return null,
            every = every,
            weekdays = when {
                nth != null -> setOf(nth.day)
                unit == RepeatUnit.WEEK -> weekdays
                unit == RepeatUnit.DAY && workdays -> WORKDAYS
                else -> emptySet()
            },
            monthDays = when {
                nth != null -> emptySet()
                unit == RepeatUnit.MONTH -> monthDays
                unit == RepeatUnit.YEAR -> setOf(yearDay.dayOfMonth)
                else -> emptySet()
            },
            ordinal = nth?.ordinal,
            months = if (unit == RepeatUnit.YEAR) setOf(yearDay.month) else months,
        ).anchored()
        val last = when (end) {
            End.NEVER -> return open
            End.DATE -> until
            End.COUNT -> open.from(open.start).take(count).last()
        }
        return if (last < open.start) null else open.copy(until = last, counted = end == End.COUNT)
    }

    companion object {
        private val WORKDAYS = DayOfWeek.entries.filter { it <= DayOfWeek.FRIDAY }.toSet()

        /** Beginnt am nächsten Termin. Eine Anzahl wird zu dem, was davon noch übrig ist. */
        fun of(task: Task, today: LocalDate): ScheduleForm {
            val rule = task.rule
            val start = task.dueOn ?: today
            val plain = ScheduleForm(start, picked = true, unit = rule.unit, every = rule.every)
            val nth = rule.ordinal?.let { NthWeekday(it, rule.weekdays.single()) }
            val withDays = when (rule.unit) {
                RepeatUnit.DAY -> plain.copy(workdays = rule.weekdays.isNotEmpty())
                RepeatUnit.WEEK -> plain.copy(weekdays = rule.weekdays, suggestsWeekday = false)
                RepeatUnit.MONTH ->
                    if (nth != null) plain.copy(monthWeekday = nth)
                    else plain.copy(monthDays = rule.monthDays, suggestsMonthDay = false)
                RepeatUnit.YEAR -> {
                    val month = rule.months.first()
                    val day = rule.monthDays.firstOrNull() ?: minOf(start.dayOfMonth, month.minLength())
                    plain.copy(yearDay = MonthDay.of(month, day), yearWeekday = nth ?: plain.yearWeekday)
                }
            }
            val left = rule.until?.let { rule.from(task.dueOn ?: rule.start).count() }
            return withDays.copy(
                byWeekday = nth != null,
                months = if (rule.unit == RepeatUnit.YEAR) emptySet() else rule.months,
                end = if (rule.until == null) End.NEVER else if (rule.counted) End.COUNT else End.DATE,
                until = rule.until ?: plain.until,
                count = left?.takeIf { rule.counted } ?: plain.count,
            )
        }
    }
}

/** "Der dritte Dienstag". [ordinal] wie in [Recurrence.ordinal]. */
internal data class NthWeekday(val ordinal: Int, val day: DayOfWeek) : Serializable {
    companion object {
        fun of(day: LocalDate) = NthWeekday(day.ordinalInMonth, day.dayOfWeek)
    }
}

/** Der erste Tipp ersetzt einen Vorschlag. Mindestens ein Eintrag bleibt immer übrig. */
private fun <T> Set<T>.toggled(item: T, replace: Boolean): Set<T> = when {
    replace -> setOf(item)
    item !in this -> this + item
    size > 1 -> this - item
    else -> this
}
