package io.github.justify87.regu.feature.tasks.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.feature.tasks.Calendar
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.ChoiceSheet
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.dayText
import io.github.justify87.regu.feature.tasks.label
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import io.github.justify87.regu.core.designsystem.R as DesignR

private val Weeks = 1L..3L

private enum class Picking { FROM, UNTIL }

@Composable
internal fun Pause?.text(today: LocalDate): String {
    if (this == null) return stringResource(R.string.tasks_pause_none)
    val back = stringResource(R.string.tasks_pause_back, until.label("EEEEdMMMM", today))
    return if (from <= today) back else stringResource(R.string.tasks_pause_planned, dayText(from, today), back)
}

/** Mit "Weiter am" gilt die Pause. [pause] ist die offene, [onSet] mit `null` beendet sie oder sagt sie ab. */
@Composable
internal fun PauseSheet(pause: Pause?, today: LocalDate, onSet: (Pause?) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_pause), onClosed) { close ->
        var from by rememberSaveable { mutableStateOf(pause?.from ?: today) }
        var picking by rememberSaveable { mutableStateOf<Picking?>(null) }
        val started = pause != null && pause.from < today
        val finish = { until: LocalDate ->
            onSet(Pause(from, until))
            close()
        }
        Text(
            text = stringResource(R.string.tasks_pause_explain),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        // Was schon läuft, hat seinen Beginn hinter sich.
        if (!started) {
            ChoiceRow(
                text = stringResource(R.string.tasks_from, dayText(from, today)),
                selected = false,
                icon = DesignR.drawable.ic_calendar,
                onClick = { picking = Picking.FROM },
            )
        }
        Text(
            text = stringResource(R.string.tasks_pause_until),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp).semantics { heading() },
        )
        val offered = Weeks.map { it to from.plusWeeks(it) }.filter { (_, day) -> day > today }
        offered.forEach { (weeks, day) ->
            ChoiceRow(
                text = pluralStringResource(R.plurals.tasks_pause_weeks, weeks.toInt(), weeks.toInt()),
                selected = day == pause?.until,
                below = day.label("EEEEdMMMM", today),
                onClick = { finish(day) },
            )
        }
        val other = pause?.until?.takeIf { until -> offered.none { it.second == until } }
        ChoiceRow(
            text = stringResource(R.string.tasks_start_other),
            selected = other != null,
            below = other?.label("EEEEdMMMM", today),
            icon = DesignR.drawable.ic_next,
            onClick = { picking = Picking.UNTIL },
        )
        if (pause != null) {
            ChoiceRow(
                text = stringResource(if (pause.from <= today) R.string.tasks_pause_end else R.string.tasks_pause_cancel),
                selected = false,
                modifier = Modifier.padding(top = 10.dp),
                onClick = {
                    onSet(null)
                    close()
                },
            )
        }
        when (picking) {
            Picking.FROM -> Calendar(
                selected = from,
                latest = null,
                earliest = today,
                onPick = { day ->
                    picking = null
                    // Eine geplante Pause verschiebt sich als Ganzes und bleibt so lang, wie sie war.
                    if (pause != null) onSet(Pause(day, day.plusDays(ChronoUnit.DAYS.between(pause.from, pause.until))))
                    from = day
                },
                onClose = { picking = null },
            )
            Picking.UNTIL -> Calendar(
                selected = pause?.until ?: from.plusWeeks(1),
                latest = null,
                earliest = maxOf(from, today).plusDays(1),
                onPick = { day ->
                    picking = null
                    finish(day)
                },
                onClose = { picking = null },
            )
            null -> Unit
        }
    }

@Composable
internal fun dayStartText(hour: Int): String =
    if (hour == 0) stringResource(R.string.tasks_day_start_midnight) else stringResource(R.string.tasks_day_start_hour, hour)

@Composable
internal fun DayStartSheet(now: Int, onPick: (Int) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_day_start), onClosed) { close ->
        Text(
            text = stringResource(R.string.tasks_day_start_explain),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        UserSettings.DAY_STARTS.forEach { hour ->
            ChoiceRow(dayStartText(hour), selected = hour == now, onClick = {
                onPick(hour)
                close()
            })
        }
    }
