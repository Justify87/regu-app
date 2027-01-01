package io.github.justify87.regu.feature.tasks

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Wählt einen Tag zwischen [earliest] und [latest], beide zählen mit und dürfen fehlen. Nur Tage, die [fits], sind wählbar.
 * Der Kalender rechnet in Millisekunden ab 1970 in UTC. Hier wird daraus sofort ein Kalendertag.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Calendar(
    selected: LocalDate?,
    latest: LocalDate?,
    onPick: (LocalDate) -> Unit,
    onClose: () -> Unit,
    taken: Set<LocalDate> = emptySet(),
    earliest: LocalDate? = null,
    fits: (LocalDate) -> Boolean = { true },
) {
    val dayMillis = ChronoUnit.DAYS.duration.toMillis()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = selected?.let { it.toEpochDay() * dayMillis },
        initialDisplayedMonthMillis = (selected ?: latest)?.let { it.toEpochDay() * dayMillis },
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val day = LocalDate.ofEpochDay(utcTimeMillis / dayMillis)
                return (latest == null || day <= latest) && (earliest == null || day >= earliest) && day !in taken && fits(day)
            }

            override fun isSelectableYear(year: Int) =
                (latest == null || year <= latest.year) && (earliest == null || year >= earliest.year)
        },
    )
    DatePickerDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onPick(LocalDate.ofEpochDay(it / dayMillis)) } },
                enabled = state.selectedDateMillis != null,
            ) {
                Text(stringResource(R.string.tasks_pick))
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.tasks_cancel)) } },
    ) {
        DatePicker(state, modifier = Modifier.verticalScroll(rememberScrollState()))
    }
}
