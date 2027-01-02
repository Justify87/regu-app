package io.github.justify87.regu.feature.tasks.edit

import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.ordinalInMonth
import java.io.Serializable
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.MonthDay

/** So viele mögliche Tage stehen zur Wahl, der Rest geht über den Kalender. */
private const val OFFERED_DAYS = 3

internal enum class End { NEVER, DATE, COUNT }

/** Alles, was auf der Seite eingegeben ist. Serializable, damit es Drehen und Beenden übersteht. */
internal data class TaskForm(
    val schedule: ScheduleForm,
    val title: String = "",
    val note: String = "",
    val category: String = "",
    val icon: IconChoice? = null,
) : Serializable {
    /** Der Name bestimmt den Vorschlag, bis selbst etwas gewählt ist. */
    fun named(text: String) =
        copy(title = text, schedule = if (schedule.chosen) schedule else schedule.suggestedBy(text))

    /** Ein Rhythmus im Namen ist jetzt eingestellt und verschwindet dort. Bliebe nichts übrig, bleibt der Name. */
    fun settled(): TaskForm {
        val rest = hearRhythm(title)?.rest
        if (schedule.chosen || rest.isNullOrEmpty() || rest.equals(title.trim(), ignoreCase = true)) return this
        return copy(title = rest, schedule = schedule.copy(chosen = true))
    }

    /** Hat sich die Aufgabe inzwischen geändert, etwa durch Nachtragen, gilt ihr neuer Termin. Eingaben bleiben. */
    fun refreshed(before: TaskForm, now: TaskForm) = if (schedule == before.schedule) copy(schedule = now.schedule) else this

    companion object {
        /** Ohne [readNames] gilt der Rhythmus von Anfang an als selbst gewählt. Dann ändert der Name nichts daran. */
        fun new(today: LocalDate, first: LocalDate, readNames: Boolean) =
            TaskForm(ScheduleForm(today, first, chosen = !readNames))

        fun of(task: Task, today: LocalDate) = TaskForm(
            schedule = ScheduleForm.of(task, today),
            title = task.title,
            note = task.note.orEmpty(),
            category = task.category.orEmpty(),
            icon = task.icon,
        )
    }
}

/**
 * Die Eingaben zur Wiederholung. Leer oder `null` heißt: kein Tag gewählt, es gilt der von [start].
 * Jede Einheit merkt sich ihre Auswahl, auch wenn gerade eine andere gewählt ist.
 */
internal data class ScheduleForm(
    val today: LocalDate,
    /** Der vorgeschlagene erste Tag, etwa der offenen Registerkarte. */
    val first: LocalDate = today,
    val picked: LocalDate? = null,
    val unit: RepeatUnit = RepeatUnit.WEEK,
    val every: Int = 1,
    val weekdays: Set<DayOfWeek> = emptySet(),
    val monthDays: Set<Int> = emptySet(),
    /** "Am 3. Dienstag" statt "am 15.". */
    val byWeekday: Boolean = false,
    val monthWeekday: NthWeekday? = null,
    val yearDay: MonthDay? = null,
    val yearByWeekday: Boolean = false,
    val yearWeekday: NthWeekday? = null,
    val months: Set<Month> = emptySet(),
    val end: End = End.NEVER,
    val until: LocalDate = first.plusMonths(6),
    val count: Int = 10,
    /** Selbst eingestellt. Der Name ändert dann nichts mehr. */
    val chosen: Boolean = false,
) : Serializable {
    /** Ist ein Tag gewählt, der zur Einheit gehört? */
    val hasDay: Boolean
        get() = when (unit) {
            RepeatUnit.DAY -> false
            RepeatUnit.WEEK -> weekdays.isNotEmpty()
            RepeatUnit.MONTH -> byWeekday || monthDays.isNotEmpty()
            RepeatUnit.YEAR -> yearDay != null
        }

    /** Ab hier wird gesucht. Wer "sonntags" wählt, meint den nächsten Sonntag, nicht den nach der offenen Karte. */
    val start: LocalDate get() = picked ?: if (hasDay) today else first

    val shownMonthWeekday: NthWeekday get() = monthWeekday ?: NthWeekday.of(start)
    val shownYearDay: MonthDay get() = yearDay ?: MonthDay.from(start)
    val shownYearWeekday: NthWeekday
        get() = yearWeekday ?: NthWeekday.of(shownYearDay.atYear(start.year).let { if (it < start) shownYearDay.atYear(start.year + 1) else it })

    fun withStart(day: LocalDate) = copy(
        picked = day,
        yearDay = if (unit == RepeatUnit.YEAR) MonthDay.from(day) else yearDay,
        yearWeekday = if (unit == RepeatUnit.YEAR) NthWeekday.of(day) else yearWeekday,
        until = if (until < day) day.plusMonths(6) else until,
        chosen = true,
    )

    fun withUnit(new: RepeatUnit) = if (new == unit) copy(chosen = true) else copy(unit = new, every = 1, chosen = true)

    fun withEvery(count: Int) = copy(every = count.coerceIn(1, MAX_EVERY), chosen = true)

    fun toggle(day: DayOfWeek) = copy(weekdays = weekdays.toggled(day), chosen = true)

    fun toggleMonthDay(day: Int) = copy(monthDays = monthDays.toggled(day), byWeekday = false, chosen = true)

    /** Anfang, Mitte oder Ende des Monats. Noch einmal antippen wählt ab. */
    fun withMonthDay(day: Int): ScheduleForm {
        val off = !byWeekday && monthDays == setOf(day)
        return copy(monthDays = if (off) emptySet() else setOf(day), byWeekday = false, chosen = true)
    }

    fun withMonthWeekday(nth: NthWeekday) = copy(byWeekday = true, monthWeekday = nth, chosen = true)

    /** Am Ersten des Monats, im laufenden Monat heute. Noch einmal antippen wählt ab. */
    fun withYearMonth(month: Month): ScheduleForm {
        val day = if (month == today.month) MonthDay.from(today) else MonthDay.of(month, 1)
        return copy(
            yearDay = day.takeIf { yearDay?.month != month }, yearByWeekday = false, yearWeekday = null, chosen = true,
        )
    }

    fun withYearByWeekday(on: Boolean) =
        copy(yearByWeekday = on, yearDay = shownYearDay, yearWeekday = shownYearWeekday, chosen = true)

    /** Alle zwölf sind dasselbe wie keine Einschränkung. */
    fun toggle(month: Month): ScheduleForm {
        val now = months.toggled(month)
        return copy(months = if (now.size == Month.entries.size) emptySet() else now, chosen = true)
    }

    fun suggestedBy(title: String): ScheduleForm {
        val rhythm = hearRhythm(title)?.rhythm ?: usualRhythm(title)
        return ScheduleForm(today, first, unit = rhythm.unit, every = rhythm.every, weekdays = rhythm.weekdays)
    }

    /** Kann es an diesem Tag losgehen? */
    fun fits(day: LocalDate): Boolean = withStart(day).copy(every = 1, end = End.NEVER).rule()?.start == day

    /** Die nächsten Tage, an denen es losgehen kann. */
    fun offeredStarts(): List<LocalDate> {
        if (!hasDay && months.isEmpty()) return listOf(today, today.plusDays(1), first).filter { it >= today }.distinct().sorted()
        val rule = copy(picked = today, every = 1, end = End.NEVER).rule() ?: return emptyList()
        return rule.from(today).take(OFFERED_DAYS).toList()
    }

    /** `null`, wenn das Ende vor dem ersten Termin liegt. */
    fun rule(): Recurrence? {
        val nth = when (unit) {
            RepeatUnit.MONTH -> shownMonthWeekday.takeIf { byWeekday }
            RepeatUnit.YEAR -> shownYearWeekday.takeIf { yearByWeekday }
            else -> null
        }
        val open = Recurrence(
            start = start,
            unit = unit,
            every = every,
            weekdays = when {
                nth != null -> setOf(nth.day)
                unit == RepeatUnit.WEEK -> weekdays.ifEmpty { setOf(start.dayOfWeek) }
                else -> emptySet()
            },
            monthDays = when {
                nth != null -> emptySet()
                unit == RepeatUnit.MONTH -> monthDays.ifEmpty { setOf(start.dayOfMonth) }
                unit == RepeatUnit.YEAR -> setOf(shownYearDay.dayOfMonth)
                else -> emptySet()
            },
            ordinal = nth?.ordinal,
            months = if (unit == RepeatUnit.YEAR) setOf(shownYearDay.month) else months,
        ).anchored()
        val last = when (end) {
            End.NEVER -> return open
            End.DATE -> until
            End.COUNT -> open.from(open.start).take(count).last()
        }
        return if (last < open.start) null else open.copy(until = last, counted = end == End.COUNT)
    }

    companion object {
        const val MAX_EVERY = 999

        /** Beginnt am nächsten Termin. Eine Anzahl wird zu dem, was davon noch übrig ist. */
        fun of(task: Task, today: LocalDate): ScheduleForm {
            val rule = task.rule
            val start = task.dueOn ?: today
            val plain = ScheduleForm(today, first = start, picked = start, unit = rule.unit, every = rule.every, chosen = true)
            val nth = rule.ordinal?.let { NthWeekday(it, rule.weekdays.single()) }
            val withDays = when (rule.unit) {
                // "Jeden Tag von Montag bis Freitag" ist dasselbe wie jede Woche an diesen Tagen.
                RepeatUnit.DAY -> if (rule.weekdays.isEmpty()) plain else plain.copy(unit = RepeatUnit.WEEK, weekdays = rule.weekdays)
                RepeatUnit.WEEK -> plain.copy(weekdays = rule.weekdays)
                RepeatUnit.MONTH -> plain.copy(byWeekday = nth != null, monthWeekday = nth, monthDays = rule.monthDays)
                RepeatUnit.YEAR -> {
                    val month = rule.months.first()
                    val day = rule.monthDays.firstOrNull() ?: minOf(start.dayOfMonth, month.minLength())
                    plain.copy(yearDay = MonthDay.of(month, day), yearByWeekday = nth != null, yearWeekday = nth)
                }
            }
            val left = rule.until?.let { rule.from(task.dueOn ?: rule.start).count() }
            return withDays.copy(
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

private fun <T> Set<T>.toggled(item: T): Set<T> = if (item in this) this - item else this + item
