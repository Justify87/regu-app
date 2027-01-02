package io.github.justify87.regu.feature.tasks.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.domain.SampleSet
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.ChoiceSheet
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.skippedText
import java.time.LocalDate
import java.time.Period

@Composable
internal fun todayText(today: LocalDate, daysAhead: Long): String =
    if (daysAhead == 0L) stringResource(R.string.tasks_test_today_real) else skippedText(today, daysAhead)

private val Steps = listOf(
    R.string.tasks_test_today_day to Period.ofDays(1),
    R.string.tasks_test_today_week to Period.ofWeeks(1),
    R.string.tasks_test_today_month to Period.ofMonths(1),
)

/** Bleibt beim Weiterstellen offen, damit mehrere Schritte nacheinander gehen. Oben steht, welcher Tag gerade gilt. */
@Composable
internal fun TodaySheet(today: LocalDate, daysAhead: Long, onAction: (SettingsAction) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_test_today), onClosed) { close ->
        Text(
            text = skippedText(today, daysAhead),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        Steps.forEach { (text, step) -> ChoiceRow(stringResource(text), selected = false, onClick = { onAction(SettingsAction.Skip(step)) }) }
        if (daysAhead != 0L) {
            ChoiceRow(
                text = stringResource(R.string.tasks_test_today_back),
                selected = false,
                below = stringResource(R.string.tasks_test_today_back_explain),
                onClick = {
                    onAction(SettingsAction.BackToRealDay)
                    close()
                },
            )
        }
    }

@Composable
internal fun countText(count: Int): String = pluralStringResource(R.plurals.tasks_categories_count, count, count)

@Composable
internal fun RefillSheet(onAction: (SettingsAction) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_test_refill), onClosed) { close ->
        Text(
            text = stringResource(R.string.tasks_test_refill_explain),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        SampleSet.entries.forEach { set ->
            val (name, count) = when (set) {
                SampleSet.EVERYDAY -> R.string.tasks_test_refill_everyday to 24
                SampleSet.MANY -> R.string.tasks_test_refill_many to 500
            }
            ChoiceRow(stringResource(name), selected = false, below = countText(count), onClick = {
                onAction(SettingsAction.Refill(set))
                close()
            })
        }
    }
