package io.github.justify87.regu.feature.tasks.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.justify87.regu.core.domain.Interval
import io.github.justify87.regu.core.domain.IntervalUnit
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.feature.tasks.BackButton
import io.github.justify87.regu.feature.tasks.Choice
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.asText
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val MAX_DIGITS = 4

@Composable
internal fun EditTaskRoute(
    taskId: Long?,
    onBack: () -> Unit,
    viewModel: EditTaskViewModel =
        assistedMetroViewModel<EditTaskViewModel, EditTaskViewModel.Factory> { create(taskId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val finished = (state as? EditTaskUiState.Ready)?.finished == true
    LaunchedEffect(finished) { if (finished) onBack() }
    EditTaskScreen(state, viewModel::onAction, onBack)
}

@Composable
internal fun EditTaskScreen(state: EditTaskUiState, onAction: (EditTaskAction) -> Unit, onBack: () -> Unit) {
    if (state is EditTaskUiState.Ready) EditTaskForm(state, onAction, onBack)
}

@Composable
private fun EditTaskForm(
    state: EditTaskUiState.Ready,
    onAction: (EditTaskAction) -> Unit,
    onBack: () -> Unit,
) {
    val task = state.task
    val before = remember { Interval.ofDays(task?.intervalDays ?: 7) }
    var title by rememberSaveable { mutableStateOf(task?.title.orEmpty()) }
    var count by rememberSaveable { mutableStateOf(if (task == null) "7" else before.count.toString()) }
    var unit by rememberSaveable { mutableStateOf(if (task == null) IntervalUnit.DAYS else before.unit) }
    var pickedDay by rememberSaveable { mutableStateOf(task?.lastDone) }
    var category by rememberSaveable { mutableStateOf(task?.category.orEmpty()) }

    val interval = count.toIntOrNull()?.takeIf { it > 0 }?.let { Interval(it, unit) }
    val lastDone = pickedDay ?: state.today

    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { insets ->
        Column(
            modifier = Modifier
                .padding(insets)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            BackButton(onBack)
            Text(stringResource(if (task == null) R.string.tasks_new else R.string.tasks_edit), style = MaterialTheme.typography.displaySmall)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.tasks_name_label)) },
                textStyle = MaterialTheme.typography.titleLarge,
                shape = MaterialTheme.shapes.large,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                ),
            )
            Section(stringResource(R.string.tasks_interval_title)) {
                OutlinedTextField(
                    value = count,
                    onValueChange = { input -> count = input.filter { it in '0'..'9' }.take(MAX_DIGITS) },
                    modifier = Modifier.widthIn(min = 96.dp, max = 128.dp),
                    label = { Text(stringResource(R.string.tasks_interval_label)) },
                    textStyle = MaterialTheme.typography.titleLarge,
                    shape = MaterialTheme.shapes.large,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                )
                IntervalUnit.entries.forEach { option ->
                    Choice(stringResource(option.label), selected = option == unit) { unit = option }
                }
            }
            LastDoneSection(state.today, lastDone, onPick = { pickedDay = it })
            CategorySection(state.categories, category, onChange = { category = it })
            Button(
                onClick = { onAction(EditTaskAction.Save(TaskInput(title, interval!!.days, lastDone, category))) },
                enabled = title.isNotBlank() && interval != null,
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            ) {
                Text(stringResource(R.string.tasks_save), style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

/** Bekannte Kategorien lassen sich antippen, eine neue entsteht durch Eintippen. */
@Composable
private fun CategorySection(known: List<String>, category: String, onChange: (String) -> Unit) {
    Section(stringResource(R.string.tasks_category_title)) {
        OutlinedTextField(
            value = category,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.tasks_category_label)) },
            textStyle = MaterialTheme.typography.titleLarge,
            shape = MaterialTheme.shapes.large,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
        )
        known.forEach { name ->
            val selected = name.equals(category.trim(), ignoreCase = true)
            Choice(name, selected) { onChange(if (selected) "" else name) }
        }
    }
}

@Composable
private fun LastDoneSection(today: LocalDate, lastDone: LocalDate, onPick: (LocalDate) -> Unit) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    val yesterday = today.minusDays(1)
    val isOther = lastDone != today && lastDone != yesterday
    Section(stringResource(R.string.tasks_last_done_title)) {
        Choice(stringResource(R.string.tasks_today), selected = lastDone == today) { onPick(today) }
        Choice(stringResource(R.string.tasks_yesterday), selected = lastDone == yesterday) { onPick(yesterday) }
        Choice(
            text = if (isOther) lastDone.asText() else stringResource(R.string.tasks_other_day),
            selected = isOther,
        ) { showCalendar = true }
    }
    if (showCalendar) {
        Calendar(
            selected = lastDone,
            latest = today,
            onPick = {
                onPick(it)
                showCalendar = false
            },
            onClose = { showCalendar = false },
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            content()
        }
    }
}

/** Der Kalender rechnet in Millisekunden ab 1970 in UTC. Hier wird daraus sofort ein Kalendertag. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Calendar(selected: LocalDate, latest: LocalDate, onPick: (LocalDate) -> Unit, onClose: () -> Unit) {
    val dayMillis = ChronoUnit.DAYS.duration.toMillis()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = selected.toEpochDay() * dayMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis / dayMillis <= latest.toEpochDay()

            override fun isSelectableYear(year: Int) = year <= latest.year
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

private val IntervalUnit.label: Int
    get() = when (this) {
        IntervalUnit.DAYS -> R.string.tasks_unit_days
        IntervalUnit.WEEKS -> R.string.tasks_unit_weeks
        IntervalUnit.MONTHS -> R.string.tasks_unit_months
    }
