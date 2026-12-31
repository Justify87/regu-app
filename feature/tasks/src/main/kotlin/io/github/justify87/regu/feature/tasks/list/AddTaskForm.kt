package io.github.justify87.regu.feature.tasks.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.domain.Interval
import io.github.justify87.regu.core.domain.IntervalUnit
import io.github.justify87.regu.feature.tasks.R

private const val MAX_DIGITS = 4

@Composable
internal fun AddTaskForm(onAdd: (TaskListAction.AddTask) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var count by rememberSaveable { mutableStateOf("7") }
    var unit by rememberSaveable { mutableStateOf(IntervalUnit.DAYS) }
    var daysAgo by rememberSaveable { mutableStateOf("0") }
    val focusManager = LocalFocusManager.current

    val interval = count.toIntOrNull()?.takeIf { it > 0 }?.let { Interval(it, unit) }
    val lastDoneDaysAgo = daysAgo.toIntOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.tasks_new_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            NumberField(
                value = count,
                onValueChange = { count = it },
                label = stringResource(R.string.tasks_interval_label),
                modifier = Modifier.width(96.dp),
            )
            IntervalUnit.entries.forEach { option ->
                FilterChip(
                    selected = option == unit,
                    onClick = { unit = option },
                    label = { Text(stringResource(option.label)) },
                )
            }
        }
        NumberField(
            value = daysAgo,
            onValueChange = { daysAgo = it },
            label = stringResource(R.string.tasks_days_ago_label),
            hint = stringResource(R.string.tasks_days_ago_hint),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                onAdd(TaskListAction.AddTask(title, interval!!.days, lastDoneDaysAgo!!))
                title = ""
                daysAgo = "0"
                focusManager.clearFocus()
            },
            enabled = title.isNotBlank() && interval != null && lastDoneDaysAgo != null,
        ) {
            Text(stringResource(R.string.tasks_save))
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(input.filter { it in '0'..'9' }.take(MAX_DIGITS)) },
        modifier = modifier,
        label = { Text(label) },
        supportingText = hint?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
    )
}

private val IntervalUnit.label: Int
    get() = when (this) {
        IntervalUnit.DAYS -> R.string.tasks_unit_days
        IntervalUnit.WEEKS -> R.string.tasks_unit_weeks
        IntervalUnit.MONTHS -> R.string.tasks_unit_months
    }
