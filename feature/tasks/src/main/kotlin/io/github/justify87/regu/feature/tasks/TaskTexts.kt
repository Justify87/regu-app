package io.github.justify87.regu.feature.tasks

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.justify87.regu.core.domain.Interval
import io.github.justify87.regu.core.domain.IntervalUnit
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit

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

/** Heute und gestern in Worten, die nächsten Tage mit Wochentag, sonst das Datum. Für die Mitte eines Satzes. */
@Composable
internal fun dayText(day: LocalDate, today: LocalDate): String = when (ChronoUnit.DAYS.between(today, day)) {
    0L -> stringResource(R.string.tasks_day_today)
    -1L -> stringResource(R.string.tasks_day_yesterday)
    in 1L..6L -> day.weekday()
    else -> day.asText()
}

/** Beschriftung einer Registerkarte. Ohne [day] ist es "Später". Ab einer Woche steht das Datum dabei. */
@Composable
internal fun tabText(day: LocalDate?, today: LocalDate): String = when {
    day == null -> stringResource(R.string.tasks_tab_later)
    day == today -> stringResource(R.string.tasks_tab_today, day.weekday())
    day < today.plusDays(7) -> day.weekday()
    else -> {
        val locale = LocalLocale.current.platformLocale
        day.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEdM"), locale))
    }
}

@Composable
internal fun LocalDate.weekday(): String =
    dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, LocalLocale.current.platformLocale)

internal fun LocalDate.asText(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
