package io.github.justify87.regu.feature.tasks.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.OptionChip
import io.github.justify87.regu.core.designsystem.OptionLook
import io.github.justify87.regu.core.designsystem.OptionState
import io.github.justify87.regu.core.designsystem.Segments
import io.github.justify87.regu.core.domain.LAST_DAY
import io.github.justify87.regu.core.domain.LAST_ORDINAL
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.feature.tasks.Calendar
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.label
import java.time.DayOfWeek
import java.time.Month
import java.time.format.TextStyle

private const val MAX_DIGITS = 3

/** Ab dieser Schriftgröße bekommen die Raster weniger Spalten. */
private const val LARGE_TEXT = 1.3f

/** Was sich zusätzlich aufklappen lässt, immer nur eines. */
private enum class Extra { COUNT, MONTHS, END }

/** Alles zur Wiederholung in einem Kasten. [open]: eine Einheit ist gewählt, darunter steht nur, was zu ihr passt. */
@Composable
internal fun RepeatCard(
    schedule: ScheduleForm,
    open: Boolean,
    onUnit: (RepeatUnit) -> Unit,
    onChange: (ScheduleForm) -> Unit,
) {
    var extra by rememberSaveable { mutableStateOf<Extra?>(null) }
    val toggle = { chosen: Extra -> extra = if (extra == chosen) null else chosen }
    val place = remember { BringIntoViewRequester() }
    val shape = listOf(schedule.unit, schedule.byWeekday, extra, schedule.end)
    var before by remember { mutableStateOf(shape) }
    LaunchedEffect(shape) {
        if (before != shape) place.show()
        before = shape
    }
    Column(
        modifier = Modifier
            .bringIntoViewRequester(place)
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Segments {
            RepeatUnit.entries.forEach { unit ->
                Option(
                    text = stringResource(unit.label),
                    selected = schedule.unit == unit,
                    suggested = schedule.unit == null && unit == RepeatUnit.WEEK,
                ) {
                    extra = null
                    onUnit(unit)
                }
            }
        }
        val unit = schedule.unit
        if (open && unit != null) {
            Distance(unit, schedule, typing = extra == Extra.COUNT, onType = { toggle(Extra.COUNT) }) {
                if (extra == Extra.COUNT) extra = null
                onChange(it)
            }
            if (extra == Extra.COUNT) {
                NumberField(
                    value = schedule.every,
                    before = stringResource(R.string.tasks_every_prefix),
                    after = stringResource(unit.plural),
                    onChange = { onChange(schedule.withEvery(it)) },
                    onDone = { extra = null },
                )
            }
            when (unit) {
                RepeatUnit.DAY -> Unit
                RepeatUnit.WEEK -> Weekdays(schedule.weekdays, schedule.suggestsWeekday) { onChange(schedule.toggle(it)) }
                RepeatUnit.MONTH -> MonthDetails(schedule, onChange)
                RepeatUnit.YEAR -> YearDetails(schedule, onChange)
            }
            Extras(unit, schedule, extra, toggle, onChange)
        }
    }
}

/** Ein Stück in einer Reihe von Möglichkeiten, von denen eine gilt. */
@Composable
private fun Option(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    suggested: Boolean = false,
    look: OptionLook = OptionLook.FILLED,
    segment: Boolean = true,
    narrow: Boolean = false,
    onClick: () -> Unit,
) {
    OptionChip(
        text = text,
        state = if (suggested) OptionState.SUGGESTED else if (selected) OptionState.SELECTED else OptionState.PLAIN,
        onClick = onClick,
        modifier = modifier,
        look = look,
        inCard = true,
        segment = segment,
        padding = if (narrow) 0.dp else if (segment) 8.dp else 14.dp,
        description = if (suggested) stringResource(R.string.tasks_suggestion) else null,
    )
}

@Composable
private fun Distance(
    unit: RepeatUnit,
    schedule: ScheduleForm,
    typing: Boolean,
    onType: () -> Unit,
    onChange: (ScheduleForm) -> Unit,
) = Segments {
    val isOther = schedule.every !in unit.common
    unit.common.forEach { count ->
        Option(
            text = if (count == 1) stringResource(unit.each) else stringResource(R.string.tasks_every_short, count),
            selected = schedule.every == count && !schedule.workdays && !typing,
        ) { onChange(schedule.withEvery(count)) }
    }
    if (unit == RepeatUnit.DAY) {
        Option(stringResource(R.string.tasks_workdays), selected = schedule.workdays && !typing) {
            onChange(schedule.copy(workdays = true, every = 1))
        }
    }
    Option(
        text = if (isOther) stringResource(R.string.tasks_every_short, schedule.every) else stringResource(R.string.tasks_every_other),
        selected = isOther || typing,
        onClick = onType,
    )
}

@Composable
private fun Weekdays(chosen: Set<DayOfWeek>, suggested: Boolean, onToggle: (DayOfWeek) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        DayOfWeek.entries.forEach { day ->
            Option(
                text = day.label(TextStyle.SHORT),
                selected = day in chosen,
                suggested = suggested && day in chosen,
                segment = false,
                narrow = true,
                modifier = Modifier.weight(1f),
            ) { onToggle(day) }
        }
    }
}

@Composable
private fun MonthDetails(schedule: ScheduleForm, onChange: (ScheduleForm) -> Unit) {
    DateOrWeekday(
        date = monthDaysText(schedule.monthDays),
        weekday = nthText(schedule.monthWeekday),
        byWeekday = schedule.byWeekday,
        onChange = { onChange(schedule.copy(byWeekday = it)) },
    )
    if (!schedule.byWeekday) {
        MonthDays(schedule.monthDays, schedule.suggestsMonthDay) { onChange(schedule.toggleMonthDay(it)) }
        return
    }
    val nth = schedule.monthWeekday
    Segments {
        val names = stringArrayResource(R.array.tasks_ordinals_short)
        (1..LAST_ORDINAL).forEach { ordinal ->
            Option(names[ordinal - 1], selected = nth.ordinal == ordinal) {
                onChange(schedule.copy(monthWeekday = nth.copy(ordinal = ordinal)))
            }
        }
    }
    Weekdays(setOf(nth.day), suggested = false) { onChange(schedule.copy(monthWeekday = nth.copy(day = it))) }
}

@Composable
private fun YearDetails(schedule: ScheduleForm, onChange: (ScheduleForm) -> Unit) {
    val month = schedule.yearDay.month.label(TextStyle.FULL)
    DateOrWeekday(
        date = schedule.yearDay.label("dMMMM"),
        weekday = stringResource(R.string.tasks_rule_in, nthText(schedule.yearWeekday), month),
        byWeekday = schedule.byWeekday,
        onChange = { onChange(schedule.copy(byWeekday = it)) },
    )
}

@Composable
private fun DateOrWeekday(date: String, weekday: String, byWeekday: Boolean, onChange: (Boolean) -> Unit) = Segments {
    Option(stringResource(R.string.tasks_on, date), selected = !byWeekday) { onChange(false) }
    Option(stringResource(R.string.tasks_on, weekday), selected = byWeekday) { onChange(true) }
}

/** Acht statt sieben Spalten, damit es nicht wie ein Kalender mit falschen Wochentagen aussieht. */
@Composable
private fun MonthDays(chosen: Set<Int>, suggested: Boolean, onToggle: (Int) -> Unit) {
    val columns = if (LocalDensity.current.fontScale > LARGE_TEXT) 6 else 8
    Grid {
        (1..<LAST_DAY).chunked(columns).forEach { days ->
            Row {
                days.forEach { day -> GridCell("$day", day in chosen, suggested, Modifier.weight(1f)) { onToggle(day) } }
                val left = columns - days.size
                if (left > 0) LastDay(chosen, suggested, Modifier.weight(left.toFloat()), onToggle)
            }
        }
        if (30 % columns == 0) LastDay(chosen, suggested, Modifier.fillMaxWidth(), onToggle)
    }
}

@Composable
private fun LastDay(chosen: Set<Int>, suggested: Boolean, modifier: Modifier, onToggle: (Int) -> Unit) =
    GridCell(stringResource(R.string.tasks_last_short), LAST_DAY in chosen, suggested, modifier) { onToggle(LAST_DAY) }

@Composable
private fun Months(chosen: Set<Month>, onToggle: (Month) -> Unit) {
    val columns = if (LocalDensity.current.fontScale > LARGE_TEXT) 4 else 6
    Grid {
        Month.entries.chunked(columns).forEach { months ->
            Row {
                months.forEach { month ->
                    GridCell(month.label(TextStyle.SHORT), month in chosen, false, Modifier.weight(1f)) { onToggle(month) }
                }
            }
        }
    }
}

@Composable
private fun Grid(content: @Composable () -> Unit) {
    Column(Modifier.clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.surface).padding(2.dp)) { content() }
}

@Composable
private fun GridCell(text: String, chosen: Boolean, suggested: Boolean, modifier: Modifier, onClick: () -> Unit) =
    Option(
        text = text,
        selected = chosen,
        suggested = chosen && suggested,
        look = OptionLook.BARE,
        segment = false,
        narrow = true,
        modifier = modifier,
        onClick = onClick,
    )

/** Selten gebraucht, darum eingeklappt: nur in manchen Monaten, und wann Schluss ist. */
@Composable
private fun Extras(
    unit: RepeatUnit,
    schedule: ScheduleForm,
    extra: Extra?,
    toggle: (Extra) -> Unit,
    onChange: (ScheduleForm) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (unit != RepeatUnit.YEAR) {
            Option(
                text = if (schedule.months.isEmpty()) stringResource(R.string.tasks_only_months)
                else stringResource(R.string.tasks_only, monthsText(schedule.months)),
                selected = schedule.months.isNotEmpty(),
                look = OptionLook.OUTLINED,
                segment = false,
            ) { toggle(Extra.MONTHS) }
        }
        Option(
            text = when (schedule.end) {
                End.NEVER -> stringResource(R.string.tasks_end)
                End.DATE -> stringResource(R.string.tasks_ends_on, schedule.until.short())
                End.COUNT -> pluralStringResource(R.plurals.tasks_ends_after, schedule.count, schedule.count)
            },
            selected = schedule.end != End.NEVER,
            look = OptionLook.OUTLINED,
            segment = false,
        ) { toggle(Extra.END) }
    }
    if (extra == Extra.MONTHS && unit != RepeatUnit.YEAR) Months(schedule.months) { onChange(schedule.toggle(it)) }
    if (extra == Extra.END) EndChoice(schedule, onChange, onDone = { toggle(Extra.END) })
}

@Composable
private fun EndChoice(schedule: ScheduleForm, onChange: (ScheduleForm) -> Unit, onDone: () -> Unit) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    Segments {
        Option(stringResource(R.string.tasks_end_never), selected = schedule.end == End.NEVER) {
            onChange(schedule.copy(end = End.NEVER))
        }
        Option(stringResource(R.string.tasks_end_date), selected = schedule.end == End.DATE) { showCalendar = true }
        Option(stringResource(R.string.tasks_end_count), selected = schedule.end == End.COUNT) {
            onChange(schedule.copy(end = End.COUNT))
        }
    }
    if (schedule.end == End.COUNT) {
        NumberField(
            value = schedule.count,
            before = stringResource(R.string.tasks_end_count_before),
            after = stringResource(R.string.tasks_end_count_after),
            onChange = { onChange(schedule.copy(count = it)) },
            onDone = onDone,
        )
    }
    if (showCalendar) {
        Calendar(
            selected = maxOf(schedule.until, schedule.start),
            earliest = schedule.start,
            latest = null,
            onPick = {
                showCalendar = false
                onChange(schedule.copy(end = End.DATE, until = it))
            },
            onClose = { showCalendar = false },
        )
    }
}

/** Die Zahl ist beim Öffnen markiert, damit Tippen sie ersetzt. Leer oder 0 ändert nichts. */
@Composable
private fun NumberField(value: Int, before: String, after: String, onChange: (Int) -> Unit, onDone: () -> Unit) {
    val focus = remember { FocusRequester() }
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue("$value", TextRange(0, "$value".length)))
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Row(
        modifier = Modifier.padding(horizontal = 8.dp),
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

private val RepeatUnit.each: Int
    get() = when (this) {
        RepeatUnit.DAY -> R.string.tasks_each_day
        RepeatUnit.WEEK -> R.string.tasks_each_week
        RepeatUnit.MONTH -> R.string.tasks_each_month
        RepeatUnit.YEAR -> R.string.tasks_each_year
    }

private val RepeatUnit.plural: Int
    get() = when (this) {
        RepeatUnit.DAY -> R.string.tasks_unit_days
        RepeatUnit.WEEK -> R.string.tasks_unit_weeks
        RepeatUnit.MONTH -> R.string.tasks_unit_months
        RepeatUnit.YEAR -> R.string.tasks_unit_years
    }

/** Diese Abstände stehen als Knopf da. Alles andere geht über die Zahl. */
private val RepeatUnit.common: List<Int>
    get() = when (this) {
        RepeatUnit.DAY -> listOf(1, 2, 3)
        RepeatUnit.WEEK -> listOf(1, 2, 3, 4)
        RepeatUnit.MONTH -> listOf(1, 2, 3, 6)
        RepeatUnit.YEAR -> listOf(1, 2, 3, 5)
    }
