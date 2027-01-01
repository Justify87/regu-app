package io.github.justify87.regu.core.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class RepeatUnit { DAY, WEEK, MONTH, YEAR }

/** Steht für "der letzte" Montag im Monat, auch wenn es nur vier gibt. */
const val LAST_ORDINAL = 5

/** Steht für den letzten Tag im Monat, auch im Februar. */
const val LAST_DAY = 31

/** So viele Abschnitte sucht [Recurrence] höchstens ab. Reicht für jede Regel, die ein Mensch eingibt. */
private const val SEARCH_LIMIT = 1_000

/**
 * Wann eine Aufgabe dran ist. Der Takt ist fest und zählt ab [start], dem ersten Termin.
 *
 * Woche: [weekdays]. Monat: [monthDays] oder der [ordinal]te der einen Angabe in [weekdays]. Jahr: wie Monat, in den
 * Monaten aus [months]. Sonst schränkt [months] nur ein, leer heißt immer. Tag mit [weekdays]: nur an diesen Tagen.
 */
data class Recurrence(
    val start: LocalDate,
    val unit: RepeatUnit,
    val every: Int = 1,
    val weekdays: Set<DayOfWeek> = emptySet(),
    val monthDays: Set<Int> = emptySet(),
    val ordinal: Int? = null,
    val months: Set<Month> = emptySet(),
    /** Der letzte mögliche Termin. */
    val until: LocalDate? = null,
    /** [until] kam aus einer Anzahl ("10-mal"). Nur für die Anzeige. */
    val counted: Boolean = false,
) {
    init {
        require(every > 0) { "Abstand $every" }
        require(monthDays.all { it in 1..LAST_DAY }) { "Monatstage $monthDays" }
        require(until == null || until >= start) { "Ende $until vor Beginn $start" }
        when (unit) {
            RepeatUnit.DAY -> require(weekdays.isEmpty() || every == 1) { "Wochentage nur bei jedem Tag" }
            RepeatUnit.WEEK -> require(weekdays.isNotEmpty()) { "Woche ohne Tag" }
            RepeatUnit.MONTH, RepeatUnit.YEAR -> require(
                if (ordinal == null) monthDays.isNotEmpty() else ordinal in 1..LAST_ORDINAL && weekdays.size == 1,
            ) { "Monat ohne Tag" }
        }
        require(unit != RepeatUnit.YEAR || months.isNotEmpty()) { "Jahr ohne Monat" }
    }

    /** Üblicher Abstand zweier Termine. Daran misst sich die Dringlichkeit. */
    val averageDays: Int
        get() = when (unit) {
            RepeatUnit.DAY -> every
            RepeatUnit.WEEK -> 7 * every / weekdays.size
            RepeatUnit.MONTH -> 30 * every / monthDays.size.coerceAtLeast(1)
            RepeatUnit.YEAR -> 365 * every
        }.coerceAtLeast(1)

    /** Der erste Termin nach [day], oder `null`, wenn keiner mehr kommt. */
    fun next(day: LocalDate): LocalDate? {
        val from = maxOf(day.plusDays(1), start)
        val base = period(start)
        val first = base + Math.ceilDiv(period(from) - base, every.toLong()) * every
        return (0L until SEARCH_LIMIT).firstNotNullOfOrNull { step ->
            datesIn(first + step * every).firstOrNull { it >= from }
        }?.takeIf { until == null || it <= until }
    }

    /** Der letzte Termin vor [day]. Geht auch hinter [start] zurück, als hätte es den Takt schon immer gegeben. */
    fun previous(day: LocalDate): LocalDate? {
        val base = period(start)
        val last = base + Math.floorDiv(period(day) - base, every.toLong()) * every
        return (0L until SEARCH_LIMIT).firstNotNullOfOrNull { step ->
            datesIn(last - step * every).lastOrNull { it < day }
        }
    }

    fun isOn(day: LocalDate): Boolean = next(day.minusDays(1)) == day

    /** Alle Termine ab [day], auch dieser selbst. */
    fun from(day: LocalDate): Sequence<LocalDate> = generateSequence(next(day.minusDays(1)), ::next)

    /** Verschiebt [start] auf den ersten Tag, der zum Muster passt. Erst ab dort zählt der Abstand. */
    fun anchored(): Recurrence {
        val first = copy(every = 1, until = null).next(start.minusDays(1)) ?: start
        return copy(start = first)
    }

    private fun period(day: LocalDate): Long = when (unit) {
        RepeatUnit.DAY -> day.toEpochDay()
        RepeatUnit.WEEK -> Math.floorDiv(day.toEpochDay() - FIRST_MONDAY, 7L)
        RepeatUnit.MONTH -> day.getLong(ChronoField.PROLEPTIC_MONTH)
        RepeatUnit.YEAR -> day.year.toLong()
    }

    private fun datesIn(period: Long): List<LocalDate> = when (unit) {
        RepeatUnit.DAY -> listOf(LocalDate.ofEpochDay(period)).filter { weekdays.isEmpty() || it.dayOfWeek in weekdays }
        RepeatUnit.WEEK -> weekdays.sorted().map { LocalDate.ofEpochDay(FIRST_MONDAY + period * 7 + it.ordinal) }
        RepeatUnit.MONTH -> daysOf(YearMonth.of(Math.floorDiv(period, 12).toInt(), Math.floorMod(period, 12) + 1))
        RepeatUnit.YEAR -> months.sorted().flatMap { daysOf(YearMonth.of(period.toInt(), it)) }
    }.filter { months.isEmpty() || it.month in months }

    private fun daysOf(month: YearMonth): List<LocalDate> = when (ordinal) {
        null -> monthDays.map { minOf(it, month.lengthOfMonth()) }.distinct().sorted().map(month::atDay)
        LAST_ORDINAL -> listOf(month.atDay(1).with(TemporalAdjusters.lastInMonth(weekdays.single())))
        else -> listOf(month.atDay(1).with(TemporalAdjusters.dayOfWeekInMonth(ordinal, weekdays.single())))
    }

    companion object {
        /** 5. Januar 1970, in Tagen seit 1970. */
        private const val FIRST_MONDAY = 4L

        /** Übersetzt die alte Angabe in Tagen (bis M08). 30 Tage waren als ein Monat gemeint, 7 als eine Woche. */
        fun ofDays(days: Int, due: LocalDate): Recurrence = when {
            days % 30 == 0 -> Recurrence(due, RepeatUnit.MONTH, days / 30, monthDays = setOf(due.dayOfMonth))
            days % 7 == 0 -> Recurrence(due, RepeatUnit.WEEK, days / 7, weekdays = setOf(due.dayOfWeek))
            else -> Recurrence(due, RepeatUnit.DAY, days)
        }
    }
}

/** Der wievielte seines Wochentags im Monat: 1 bis 4, ab dem 29. immer [LAST_ORDINAL]. */
val LocalDate.ordinalInMonth: Int get() = if (dayOfMonth > 28) LAST_ORDINAL else (dayOfMonth + 6) / 7

/**
 * Der nächste Termin nach einer Erledigung an [day]. Der Takt bleibt fest: Freitags fällig und erst am Sonntag
 * erledigt heißt wieder Freitag. Wer vor dem Termin [due] erledigt, hat ihn damit abgehakt.
 */
fun Recurrence.nextDue(due: LocalDate, day: LocalDate): LocalDate? = next(maxOf(due, day))

/** Gehört ein nachgetragener Tag zum Termin [due]? Liegt er näher am vorigen, ändert er nur den Verlauf. */
fun Recurrence.countsFor(due: LocalDate, day: LocalDate): Boolean {
    val gap = previous(due)?.let { ChronoUnit.DAYS.between(it, due) } ?: averageDays.toLong()
    return ChronoUnit.DAYS.between(day, due) * 2 < gap
}

/** Der erste offene Termin einer neuen Regel. Was seit ihrem Beginn schon erledigt wurde, zählt mit. */
fun Recurrence.firstDue(lastDone: LocalDate?): LocalDate? =
    if (lastDone == null || lastDone < start) start else next(lastDone)
