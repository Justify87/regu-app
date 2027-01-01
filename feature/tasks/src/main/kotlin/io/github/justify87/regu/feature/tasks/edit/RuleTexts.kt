package io.github.justify87.regu.feature.tasks.edit

import android.icu.text.ListFormatter
import androidx.annotation.PluralsRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import io.github.justify87.regu.core.domain.LAST_DAY
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.dayText
import io.github.justify87.regu.feature.tasks.label
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.MonthDay
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle

/** Die ganze Regel als Satz: "Alle 2 Wochen am Mo und Do, nur März bis Sep". */
@Composable
internal fun ruleText(rule: Recurrence): String {
    var text = baseText(rule).replaceFirstChar { it.titlecase(LocalLocale.current.platformLocale) }
    if (rule.unit != RepeatUnit.YEAR && rule.months.isNotEmpty()) {
        text = stringResource(R.string.tasks_rule_only, text, monthsText(rule.months))
    }
    val until = rule.until ?: return text
    return if (rule.counted) {
        val times = rule.from(rule.start).count()
        pluralStringResource(R.plurals.tasks_rule_times, times, text, times)
    } else {
        stringResource(R.string.tasks_rule_until, text, until.short())
    }
}

@Composable
private fun baseText(rule: Recurrence): String {
    val every = everyPlain(rule.unit, rule.every)
    return when {
        rule.ordinal != null -> {
            val day = nthText(NthWeekday(rule.ordinal!!, rule.weekdays.single()))
            val month = rule.months.firstOrNull()?.takeIf { rule.unit == RepeatUnit.YEAR }
            stringResource(
                R.string.tasks_rule_on,
                every,
                if (month == null) day else stringResource(R.string.tasks_rule_in, day, month.label(TextStyle.FULL)),
            )
        }
        rule.unit == RepeatUnit.DAY -> if (rule.weekdays.isEmpty()) every else stringResource(R.string.tasks_rule_workdays)
        rule.unit == RepeatUnit.WEEK -> {
            val days = rule.weekdays.sorted()
            val single = days.singleOrNull()?.label(TextStyle.FULL)
            when {
                rule.every == 1 && days == WORKDAYS -> stringResource(R.string.tasks_rule_workdays)
                single == null -> stringResource(R.string.tasks_rule_on, every, days.map { it.label(TextStyle.SHORT) }.joined())
                rule.every == 1 -> stringResource(R.string.tasks_rule_weekday, single)
                else -> stringResource(R.string.tasks_rule_on, every, single)
            }
        }
        rule.unit == RepeatUnit.MONTH -> stringResource(R.string.tasks_rule_on, every, monthDaysText(rule.monthDays))
        else -> stringResource(
            R.string.tasks_rule_on, every, MonthDay.of(rule.months.first(), rule.monthDays.first()).label("dMMMM"),
        )
    }
}

private val WORKDAYS = DayOfWeek.entries.filter { it <= DayOfWeek.FRIDAY }

@Composable
private fun everyPlain(unit: RepeatUnit, every: Int) = pluralStringResource(unit.everyText, every, every)

/** "Alle 2 Wochen", ohne Tag. */
@Composable
internal fun everyText(unit: RepeatUnit, every: Int): String =
    everyPlain(unit, every).replaceFirstChar { it.titlecase(LocalLocale.current.platformLocale) }

/** "Ab Sonntag, 3. Januar". Ist kein Tag gewählt, steht dabei, welcher dann immer gilt. */
@Composable
internal fun firstText(day: LocalDate, schedule: ScheduleForm): String {
    val from = stringResource(R.string.tasks_from, dayText(day, schedule.today))
    val always = when {
        schedule.hasDay -> return from
        schedule.unit == RepeatUnit.DAY -> return from
        schedule.unit == RepeatUnit.WEEK -> stringArrayResource(R.array.tasks_always_weekday)[day.dayOfWeek.ordinal]
        schedule.unit == RepeatUnit.MONTH -> stringResource(R.string.tasks_always_on, monthDaysText(setOf(schedule.start.dayOfMonth)))
        else -> stringResource(R.string.tasks_always_on, schedule.shownYearDay.label("dMMMM"))
    }
    return stringResource(R.string.tasks_from_always, from, always)
}

@Composable
internal fun nextText(day: LocalDate, today: LocalDate): String = stringResource(
    when {
        day < today -> R.string.tasks_due_since
        day <= today.plusDays(1) -> R.string.tasks_next_time
        else -> R.string.tasks_next_time_on
    },
    dayText(day, today),
)

/** Die beiden Termine nach [first], damit der Abstand klar ist. */
@Composable
internal fun afterwardsText(rule: Recurrence, first: LocalDate, today: LocalDate): String? {
    val dates = remember(rule, first) { rule.from(first.plusDays(1)).take(2).toList() }
    if (dates.isEmpty()) return null
    return stringResource(R.string.tasks_afterwards, dates.map { it.label("dMMMM", today) }.joined())
}

/** Was unter "Mehr Möglichkeiten" eingestellt ist, oder `null`. */
@Composable
internal fun extrasText(schedule: ScheduleForm): String? = listOfNotNull(
    if (schedule.unit == RepeatUnit.YEAR && schedule.yearByWeekday) stringResource(R.string.tasks_on, nthText(schedule.shownYearWeekday)) else null,
    if (schedule.unit == RepeatUnit.MONTH && schedule.byWeekday) stringResource(R.string.tasks_on, nthText(schedule.shownMonthWeekday)) else null,
    if (schedule.unit != RepeatUnit.YEAR && schedule.months.isNotEmpty()) stringResource(R.string.tasks_only, monthsText(schedule.months)) else null,
    endText(schedule),
).joinToString(", ").ifEmpty { null }

@Composable
internal fun endText(schedule: ScheduleForm): String? = when (schedule.end) {
    End.NEVER -> null
    End.DATE -> stringResource(R.string.tasks_ends_on, schedule.until.short())
    End.COUNT -> pluralStringResource(R.plurals.tasks_ends_after, schedule.count, schedule.count)
}

/** Für den schmalen Knopf: "1., 15." und "letzter". */
@Composable
internal fun monthDaysShort(days: Set<Int>): String {
    val last = stringResource(R.string.tasks_last_short)
    return days.sorted().joinToString { if (it == LAST_DAY) last else "$it." }
}

@get:PluralsRes
private val RepeatUnit.everyText: Int
    get() = when (this) {
        RepeatUnit.DAY -> R.plurals.tasks_every_days
        RepeatUnit.WEEK -> R.plurals.tasks_every_weeks
        RepeatUnit.MONTH -> R.plurals.tasks_every_months
        RepeatUnit.YEAR -> R.plurals.tasks_every_years
    }

/** "1. und 15." */
@Composable
internal fun monthDaysText(days: Set<Int>): String {
    val last = stringResource(R.string.tasks_last_day)
    val number = stringResource(R.string.tasks_month_day)
    return days.sorted().map { if (it == LAST_DAY) last else number.format(it) }.joined()
}

/** "3. Dienstag" */
@Composable
internal fun nthText(nth: NthWeekday): String = stringResource(
    R.string.tasks_nth_weekday,
    stringArrayResource(R.array.tasks_ordinals)[nth.ordinal - 1],
    nth.day.label(TextStyle.FULL),
)

/** Ab drei Monaten am Stück "März bis Sep", sonst einzeln. */
@Composable
internal fun monthsText(months: Set<Month>): String {
    val sorted = months.sorted()
    val inARow = sorted.size > 2 && sorted.last().value - sorted.first().value == sorted.size - 1
    if (!inARow) return sorted.map { it.label(TextStyle.SHORT) }.joined()
    return stringResource(R.string.tasks_range, sorted.first().label(TextStyle.SHORT), sorted.last().label(TextStyle.SHORT))
}

internal fun LocalDate.short(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

@Composable
private fun List<String>.joined(): String =
    ListFormatter.getInstance(LocalLocale.current.platformLocale).format(this)
