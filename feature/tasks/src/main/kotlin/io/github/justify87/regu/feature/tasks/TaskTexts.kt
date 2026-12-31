package io.github.justify87.regu.feature.tasks

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.justify87.regu.core.domain.Interval
import io.github.justify87.regu.core.domain.IntervalUnit
import io.github.justify87.regu.core.domain.Urgency
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun dueText(urgency: Urgency): String {
    val overdue = urgency.overdueDays.toInt()
    return when {
        overdue < 0 -> pluralStringResource(R.plurals.tasks_due_in, -overdue, -overdue)
        overdue == 0 -> stringResource(R.string.tasks_due_today)
        else -> pluralStringResource(R.plurals.tasks_overdue, overdue, overdue)
    }
}

@Composable
internal fun intervalText(intervalDays: Int): String {
    val interval = Interval.ofDays(intervalDays)
    val text = when (interval.unit) {
        IntervalUnit.DAYS -> R.plurals.tasks_every_days
        IntervalUnit.WEEKS -> R.plurals.tasks_every_weeks
        IntervalUnit.MONTHS -> R.plurals.tasks_every_months
    }
    return pluralStringResource(text, interval.count, interval.count)
}

/** Heute und gestern in Worten, sonst das Datum. Für die Mitte eines Satzes, also klein. */
@Composable
internal fun dayText(day: LocalDate, today: LocalDate): String = when (day) {
    today -> stringResource(R.string.tasks_last_done_today)
    today.minusDays(1) -> stringResource(R.string.tasks_last_done_yesterday)
    else -> day.asText()
}

internal fun LocalDate.asText(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
