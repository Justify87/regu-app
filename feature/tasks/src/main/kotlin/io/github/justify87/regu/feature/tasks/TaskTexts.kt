package io.github.justify87.regu.feature.tasks

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.justify87.regu.core.domain.Interval
import io.github.justify87.regu.core.domain.IntervalUnit
import io.github.justify87.regu.core.domain.Task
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

/** Rhythmus und, falls vorhanden, Kategorie in einer Zeile. */
@Composable
internal fun intervalText(task: Task): String {
    val interval = Interval.ofDays(task.intervalDays)
    val text = when (interval.unit) {
        IntervalUnit.DAYS -> R.plurals.tasks_every_days
        IntervalUnit.WEEKS -> R.plurals.tasks_every_weeks
        IntervalUnit.MONTHS -> R.plurals.tasks_every_months
    }
    return listOfNotNull(pluralStringResource(text, interval.count, interval.count), task.category)
        .joinToString(" · ")
}

internal fun LocalDate.asText(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
