package io.github.justify87.regu.feature.tasks.edit

import android.icu.text.ListFormatter
import androidx.annotation.PluralsRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import io.github.justify87.regu.core.domain.LAST_DAY
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.label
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
    val every = pluralStringResource(rule.unit.everyText, rule.every, rule.every)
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
