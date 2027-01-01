package io.github.justify87.regu.feature.tasks.edit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.OptionChip
import io.github.justify87.regu.core.designsystem.OptionLook
import io.github.justify87.regu.core.designsystem.Segments
import io.github.justify87.regu.core.domain.LAST_DAY
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.RoundButton
import io.github.justify87.regu.feature.tasks.label
import io.github.justify87.regu.core.designsystem.R as DesignR
import java.time.DayOfWeek
import java.time.Month
import java.time.format.TextStyle

private const val MAX_DIGITS = 3
private const val MIDDLE_DAY = 15

/** Ab dieser Schriftgröße bekommen die Raster weniger Spalten. */
private const val LARGE_TEXT = 1.3f

/**
 * Zuerst die Einheit, dann welcher Tag, dann der Abstand. Zu sehen ist nur, was zur Einheit passt.
 * [onDay] öffnet die genaue Wahl des Tages im Monat, [onNumber] die Eingabe des Abstands als Zahl.
 */
@Composable
internal fun RhythmPicker(
    schedule: ScheduleForm,
    onDay: () -> Unit,
    onNumber: () -> Unit,
    onChange: ((ScheduleForm) -> ScheduleForm) -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Segments {
            RepeatUnit.entries.forEach { unit ->
                OptionChip(stringResource(unit.label), schedule.unit == unit, { onChange { it.withUnit(unit) } }, look = OptionLook.TONAL)
            }
        }
        when (schedule.unit) {
            RepeatUnit.DAY -> Unit
            RepeatUnit.WEEK -> Weekdays(schedule.weekdays) { day -> onChange { it.toggle(day) } }
            RepeatUnit.MONTH -> PartsOfMonth(schedule, onDay, onChange)
            RepeatUnit.YEAR -> Months(setOfNotNull(schedule.yearDay?.month)) { month -> onChange { it.withYearMonth(month) } }
        }
        Distance(schedule, onNumber, onChange)
    }
}

@Composable
internal fun Weekdays(chosen: Set<DayOfWeek>, onToggle: (DayOfWeek) -> Unit) = Segments {
    DayOfWeek.entries.forEach { day ->
        OptionChip(day.label(TextStyle.SHORT), day in chosen, { onToggle(day) }, description = day.label(TextStyle.FULL))
    }
}

@Composable
private fun PartsOfMonth(schedule: ScheduleForm, onDay: () -> Unit, onChange: ((ScheduleForm) -> ScheduleForm) -> Unit) = Segments {
    val parts = listOf(R.string.tasks_month_start to 1, R.string.tasks_month_middle to MIDDLE_DAY, R.string.tasks_month_end to LAST_DAY)
    val known = parts.any { (_, day) -> schedule.monthDays == setOf(day) }
    parts.forEach { (name, day) ->
        OptionChip(
            text = stringResource(name),
            selected = !schedule.byWeekday && schedule.monthDays == setOf(day),
            onClick = { onChange { it.withMonthDay(day) } },
        )
    }
    val nth = schedule.shownMonthWeekday
    val other = schedule.byWeekday || schedule.monthDays.isNotEmpty() && !known
    OptionChip(
        text = when {
            schedule.byWeekday -> stringResource(
                R.string.tasks_nth_weekday, stringArrayResource(R.array.tasks_ordinals_short)[nth.ordinal - 1], nth.day.label(TextStyle.SHORT),
            )
            other -> monthDaysShort(schedule.monthDays)
            else -> stringResource(R.string.tasks_month_other)
        },
        selected = other,
        onClick = onDay,
    )
}

@Composable
private fun Distance(schedule: ScheduleForm, onNumber: () -> Unit, onChange: ((ScheduleForm) -> ScheduleForm) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(onClickLabel = stringResource(R.string.tasks_every_type), onClick = onNumber),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(everyText(schedule.unit, schedule.every), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 4.dp))
        }
        RoundButton(
            icon = DesignR.drawable.ic_remove,
            description = stringResource(R.string.tasks_every_less),
            onClick = { onChange { it.withEvery(it.every - 1) } },
            enabled = schedule.every > 1,
        )
        RoundButton(
            icon = DesignR.drawable.ic_add,
            description = stringResource(R.string.tasks_every_more),
            onClick = { onChange { it.withEvery(it.every + 1) } },
        )
    }
}

/** Acht statt sieben Spalten, damit es nicht wie ein Kalender mit falschen Wochentagen aussieht. */
@Composable
internal fun MonthDays(chosen: Set<Int>, onToggle: (Int) -> Unit) {
    val columns = if (LocalDensity.current.fontScale > LARGE_TEXT) 6 else 8
    Column {
        (1..<LAST_DAY).chunked(columns).forEach { days ->
            Row {
                days.forEach { day -> OptionChip("$day", day in chosen, { onToggle(day) }, Modifier.weight(1f), OptionLook.BARE) }
                val left = columns - days.size
                if (left > 0) LastDay(chosen, Modifier.weight(left.toFloat()), onToggle)
            }
        }
        if (30 % columns == 0) LastDay(chosen, Modifier.fillMaxWidth(), onToggle)
    }
}

@Composable
private fun LastDay(chosen: Set<Int>, modifier: Modifier, onToggle: (Int) -> Unit) =
    OptionChip(stringResource(R.string.tasks_last_short), LAST_DAY in chosen, { onToggle(LAST_DAY) }, modifier, OptionLook.BARE)

@Composable
internal fun Months(chosen: Set<Month>, onToggle: (Month) -> Unit) {
    val columns = if (LocalDensity.current.fontScale > LARGE_TEXT) 4 else 6
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Month.entries.chunked(columns).forEach { months ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                months.forEach { month ->
                    OptionChip(
                        text = month.label(TextStyle.SHORT),
                        selected = month in chosen,
                        onClick = { onToggle(month) },
                        modifier = Modifier.weight(1f),
                        description = month.label(TextStyle.FULL),
                    )
                }
            }
        }
    }
}

/** Die Zahl ist beim Öffnen markiert, damit Tippen sie ersetzt. Leer oder 0 ändert nichts. */
@Composable
internal fun NumberField(value: Int, before: String, after: String, onChange: (Int) -> Unit, onDone: () -> Unit) {
    val focus = remember { FocusRequester() }
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue("$value", TextRange(0, "$value".length)))
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Row(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(before, style = MaterialTheme.typography.bodyLarge)
        OutlinedTextField(
            value = field,
            onValueChange = { input ->
                if (input.text.length > MAX_DIGITS || input.text.any { it !in '0'..'9' }) return@OutlinedTextField
                field = input
                input.text.toIntOrNull()?.takeIf { it > 0 }?.let(onChange)
            },
            modifier = Modifier.width(88.dp).focusRequester(focus),
            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
            shape = MaterialTheme.shapes.large,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
        )
        Text(after, style = MaterialTheme.typography.bodyLarge)
    }
}

private val RepeatUnit.label: Int
    get() = when (this) {
        RepeatUnit.DAY -> R.string.tasks_unit_day
        RepeatUnit.WEEK -> R.string.tasks_unit_week
        RepeatUnit.MONTH -> R.string.tasks_unit_month
        RepeatUnit.YEAR -> R.string.tasks_unit_year
    }

internal val RepeatUnit.plural: Int
    get() = when (this) {
        RepeatUnit.DAY -> R.string.tasks_unit_days
        RepeatUnit.WEEK -> R.string.tasks_unit_weeks
        RepeatUnit.MONTH -> R.string.tasks_unit_months
        RepeatUnit.YEAR -> R.string.tasks_unit_years
    }
