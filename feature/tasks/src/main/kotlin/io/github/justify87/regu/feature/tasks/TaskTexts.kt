package io.github.justify87.regu.feature.tasks

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.TemporalAccessor

/** Beschriftung einer Registerkarte. Ohne [day] ist es "Später". Ab einer Woche steht das Datum dabei. */
@Composable
internal fun tabText(day: LocalDate?, today: LocalDate): String = when {
    day == null -> stringResource(R.string.tasks_tab_later)
    day == today -> stringResource(R.string.tasks_tab_today, day.dayOfWeek.label(TextStyle.FULL))
    day < today.plusDays(7) -> day.dayOfWeek.label(TextStyle.FULL)
    else -> day.label("EEEEdM")
}

/** Mitten im Satz: "heute", "Samstag", "Mo, 11. Januar". */
@Composable
internal fun startText(day: LocalDate, today: LocalDate): String = when {
    day == today -> stringResource(R.string.tasks_day_today)
    day > today && day < today.plusDays(7) -> day.dayOfWeek.label(TextStyle.FULL)
    else -> "${day.dayOfWeek.label(TextStyle.SHORT)}, ${day.label("dMMMM", today)}"
}

/** Ausführlich: "heute", "morgen", "Sonntag, 3. Januar". */
@Composable
internal fun dayText(day: LocalDate, today: LocalDate): String = when (day) {
    today -> stringResource(R.string.tasks_day_today)
    today.plusDays(1) -> stringResource(R.string.tasks_day_tomorrow)
    else -> day.label("EEEEdMMMM", today)
}

/** Ein vorgestellter Tag. Das Jahr steht dabei, wenn es nicht mehr das echte ist. */
@Composable
internal fun skippedText(day: LocalDate, daysAhead: Long): String = day.label("EEEEdMMMM", today = day.minusDays(daysAhead))

/** Kurz für die nächsten Termine: "heute", "Mo 1. Feb". */
@Composable
internal fun nextDateText(day: LocalDate, today: LocalDate): String =
    if (day == today) stringResource(R.string.tasks_day_today)
    else "${day.dayOfWeek.label(TextStyle.SHORT)} ${day.label("dMMM", today)}"

/** Das Jahr steht nur dabei, wenn es ein anderes ist. */
@Composable
internal fun LocalDate.label(pattern: String, today: LocalDate) = label(if (year == today.year) pattern else pattern + "yyyy")

/** [pattern] nennt nur die Bestandteile. Reihenfolge und Punkte bestimmt die Sprache. */
@Composable
internal fun TemporalAccessor.label(pattern: String): String {
    val locale = LocalLocale.current.platformLocale
    return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, pattern), locale).format(this).removeSuffix(".")
}

/** Ohne Punkt: "Mo" statt "Mo.". */
@Composable
internal fun DayOfWeek.label(style: TextStyle): String =
    getDisplayName(style.asStandalone(), LocalLocale.current.platformLocale).removeSuffix(".")

@Composable
internal fun Month.label(style: TextStyle): String =
    getDisplayName(style.asStandalone(), LocalLocale.current.platformLocale).removeSuffix(".")

internal fun LocalDate.asText(): String = format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
