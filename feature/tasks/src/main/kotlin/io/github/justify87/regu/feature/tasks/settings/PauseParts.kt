package io.github.justify87.regu.feature.tasks.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.ChoiceSheet
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.dayText
import io.github.justify87.regu.feature.tasks.label
import java.time.LocalDate

@Composable
internal fun Pause?.text(today: LocalDate): String {
    if (this == null) return stringResource(R.string.tasks_pause_none)
    val back = stringResource(R.string.tasks_pause_back, until.label("EEEEdMMMM", today))
    return if (from <= today) back else stringResource(R.string.tasks_pause_planned, dayText(from, today), back)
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
