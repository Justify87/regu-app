package io.github.justify87.regu.feature.tasks.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.OptionChip
import io.github.justify87.regu.core.designsystem.Segments
import io.github.justify87.regu.core.domain.LAST_ORDINAL
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.Calendar
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.MainButton
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.label
import io.github.justify87.regu.feature.tasks.nextDateText
import java.time.LocalDate
import java.time.format.TextStyle
import io.github.justify87.regu.core.designsystem.R as DesignR

private const val SHOWN_DATES = 3

/** Was sich auf der Seite aufklappt, immer nur eines. */
internal enum class MorePart { DATE, WEEKDAY, MONTHS, END }

/** Alles Seltene zur Wiederholung. Die Überschrift ist die Regel als Satz und ändert sich mit. */
@Composable
internal fun MorePage(
    schedule: ScheduleForm,
    part: MorePart?,
    onPart: (MorePart?) -> Unit,
    onChange: ((ScheduleForm) -> ScheduleForm) -> Unit,
    onApply: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val rule = remember(schedule) { schedule.rule() }
    val toggle = { chosen: MorePart -> onPart(chosen.takeIf { it != part }) }
    PaperPage(
        name = stringResource(R.string.tasks_extras),
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onBack) },
        title = {
            Text(
                text = if (rule == null) stringResource(R.string.tasks_no_dates) else ruleText(rule),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.heightIn(min = 48.dp).wrapContentHeight().semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
            )
        },
        button = { MainButton(stringResource(R.string.tasks_pick), { if (rule != null) onApply() }) },
        scroll = rememberScrollState(),
    ) {
        when (schedule.unit) {
            RepeatUnit.MONTH -> DayOfMonth(schedule, part, toggle, onChange)
            RepeatUnit.YEAR -> DayOfYear(schedule, onChange)
            else -> Unit
        }
        if (schedule.unit != RepeatUnit.YEAR) {
            val months = schedule.months
            InfoLine(
                icon = DesignR.drawable.ic_calendar,
                text = if (months.isEmpty()) stringResource(R.string.tasks_all_months) else stringResource(R.string.tasks_only, monthsText(months)),
                filled = months.isNotEmpty(),
                onClick = { toggle(MorePart.MONTHS) },
            )
            if (part == MorePart.MONTHS) Opened { Months(months) { month -> onChange { it.toggle(month) } } }
        }
        InfoLine(
            icon = DesignR.drawable.ic_flag,
            text = endText(schedule) ?: stringResource(R.string.tasks_no_end),
            filled = schedule.end != End.NEVER,
            onClick = { toggle(MorePart.END) },
        )
        if (part == MorePart.END) EndChoice(schedule, onChange)
        if (rule != null) {
            Text(
                text = datesText(rule, schedule.today),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun Opened(content: @Composable () -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), Arrangement.spacedBy(8.dp)) { content() }
}

@Composable
private fun DayOfMonth(
    schedule: ScheduleForm,
    part: MorePart?,
    toggle: (MorePart) -> Unit,
    onChange: ((ScheduleForm) -> ScheduleForm) -> Unit,
) = Column(Modifier.padding(bottom = 10.dp)) {
    val side = Modifier.padding(horizontal = 8.dp)
    val nth = schedule.shownMonthWeekday
    val days = schedule.monthDays.ifEmpty { setOf(schedule.start.dayOfMonth) }
    ChoiceRow(
        text = stringResource(R.string.tasks_on, monthDaysText(days)),
        selected = !schedule.byWeekday,
        onClick = {
            if (schedule.byWeekday) onChange { it.copy(byWeekday = false) }
            toggle(MorePart.DATE)
        },
        modifier = side,
    )
    if (part == MorePart.DATE) Opened { MonthDays(days) { day -> onChange { it.toggleMonthDay(day) } } }
    ChoiceRow(
        text = stringResource(R.string.tasks_on, nthText(nth)),
        selected = schedule.byWeekday,
        onClick = {
            onChange { it.withMonthWeekday(nth) }
            toggle(MorePart.WEEKDAY)
        },
        modifier = side,
    )
    if (part == MorePart.WEEKDAY) {
        Opened {
            val names = stringArrayResource(R.array.tasks_ordinals_short)
            Segments {
                (1..LAST_ORDINAL).forEach { ordinal ->
                    OptionChip(names[ordinal - 1], nth.ordinal == ordinal, { onChange { it.withMonthWeekday(nth.copy(ordinal = ordinal)) } })
                }
            }
            Weekdays(setOf(nth.day)) { day -> onChange { it.withMonthWeekday(nth.copy(day = day)) } }
        }
    }
}

@Composable
private fun DayOfYear(schedule: ScheduleForm, onChange: ((ScheduleForm) -> ScheduleForm) -> Unit) =
    Column(Modifier.padding(horizontal = 8.dp).padding(bottom = 10.dp)) {
        val month = schedule.shownYearDay.month.label(TextStyle.FULL)
        ChoiceRow(
            text = stringResource(R.string.tasks_on, schedule.shownYearDay.label("dMMMM")),
            selected = !schedule.yearByWeekday,
            onClick = { onChange { it.withYearByWeekday(false) } },
        )
        ChoiceRow(
            text = stringResource(R.string.tasks_on, stringResource(R.string.tasks_rule_in, nthText(schedule.shownYearWeekday), month)),
            selected = schedule.yearByWeekday,
            onClick = { onChange { it.withYearByWeekday(true) } },
        )
    }

@Composable
private fun EndChoice(schedule: ScheduleForm, onChange: ((ScheduleForm) -> ScheduleForm) -> Unit) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    Opened {
        Segments {
            OptionChip(stringResource(R.string.tasks_end_never), schedule.end == End.NEVER, { onChange { it.copy(end = End.NEVER) } })
            OptionChip(stringResource(R.string.tasks_end_date), schedule.end == End.DATE, { showCalendar = true })
            OptionChip(stringResource(R.string.tasks_end_count), schedule.end == End.COUNT, { onChange { it.copy(end = End.COUNT) } })
        }
    }
    if (schedule.end == End.COUNT) {
        NumberField(
            value = schedule.count,
            before = stringResource(R.string.tasks_end_count_before),
            after = stringResource(R.string.tasks_end_count_after),
            onChange = { number -> onChange { it.copy(count = number) } },
            onDone = {},
        )
    }
    if (showCalendar) {
        Calendar(
            selected = maxOf(schedule.until, schedule.start),
            earliest = schedule.start,
            latest = null,
            onPick = { day ->
                showCalendar = false
                onChange { it.copy(end = End.DATE, until = day) }
            },
            onClose = { showCalendar = false },
        )
    }
}

@Composable
private fun datesText(rule: Recurrence, today: LocalDate): String {
    val dates = remember(rule) { rule.from(rule.start).take(SHOWN_DATES + 1).toList() }
    val shown = dates.take(SHOWN_DATES).map { nextDateText(it, today) }.joinToString(" · ")
    return stringResource(R.string.tasks_next_dates, if (dates.size > SHOWN_DATES) "$shown …" else shown)
}
