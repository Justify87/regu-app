package io.github.justify87.regu.feature.tasks.edit

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.domain.Interval
import io.github.justify87.regu.core.domain.IntervalUnit
import io.github.justify87.regu.feature.tasks.Calendar
import io.github.justify87.regu.feature.tasks.Choice
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.asText
import io.github.justify87.regu.feature.tasks.dayText
import io.github.justify87.regu.feature.tasks.intervalText
import io.github.justify87.regu.feature.tasks.weekday
import io.github.justify87.regu.core.designsystem.R as DesignR
import java.time.LocalDate

private const val MAX_DIGITS = 4

@Composable
internal fun TitleField(title: String, onChange: (String) -> Unit, focusFirst: Boolean, onDone: () -> Unit) {
    val focus = remember { FocusRequester() }
    // Nur beim ersten Öffnen, nicht nach dem Drehen des Handys.
    var focused by rememberSaveable { mutableStateOf(!focusFirst) }
    LaunchedEffect(Unit) {
        if (!focused) focus.requestFocus()
        focused = true
    }
    OutlinedTextField(
        value = title,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
        label = { Text(stringResource(R.string.tasks_name_label)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.large,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

private enum class Panel { INTERVAL, DAY, CATEGORY }

/**
 * Drei Knöpfe zeigen die Werte. Antippen klappt darunter die Auswahl auf, immer nur eine.
 * [day] ist die letzte Erledigung ([isLastDone]) oder der erste Termin.
 */
@Composable
internal fun Details(
    interval: Interval?,
    count: String,
    onCount: (String) -> Unit,
    unit: IntervalUnit,
    onUnit: (IntervalUnit) -> Unit,
    today: LocalDate,
    day: LocalDate,
    isLastDone: Boolean,
    onDay: (LocalDate) -> Unit,
    categories: List<String>,
    category: String,
    onCategory: (String) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf<Panel?>(null) }
    val toggle = { panel: Panel -> open = if (open == panel) null else panel }
    Options {
        ValueChip(
            text = interval?.let { intervalText(it.days) } ?: stringResource(R.string.tasks_interval_title),
            open = open == Panel.INTERVAL,
        ) { toggle(Panel.INTERVAL) }
        ValueChip(
            text = stringResource(if (isLastDone) R.string.tasks_last_done else R.string.tasks_due, dayText(day, today)),
            open = open == Panel.DAY,
        ) { toggle(Panel.DAY) }
        ValueChip(
            text = category.ifBlank { stringResource(R.string.tasks_category_title) },
            open = open == Panel.CATEGORY,
        ) { toggle(Panel.CATEGORY) }
    }
    AnimatedContent(open, label = "Auswahl") { panel ->
        if (panel == null) return@AnimatedContent
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
        ) {
            Column(Modifier.padding(12.dp)) {
                when (panel) {
                    Panel.INTERVAL -> IntervalOptions(count, onCount, unit, onUnit)
                    Panel.DAY -> if (isLastDone) LastDoneOptions(today, day, onDay) else FirstDueOptions(today, day, onDay)
                    Panel.CATEGORY -> CategoryOptions(categories, category, onCategory)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ValueChip(text: String, open: Boolean, onToggle: () -> Unit) {
    ToggleButton(
        checked = open,
        onCheckedChange = { onToggle() },
        modifier = Modifier.heightIn(min = 48.dp),
        // Eine Stufe kräftiger als üblich, sonst hebt sich der Knopf kaum vom Blatt ab.
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
    ) {
        Text(text, modifier = Modifier.weight(1f, fill = false))
        Icon(
            painter = painterResource(DesignR.drawable.ic_expand),
            contentDescription = null,
            modifier = Modifier.padding(start = 6.dp).size(16.dp).rotate(if (open) 180f else 0f),
        )
    }
}

@Composable
private fun IntervalOptions(
    count: String,
    onCount: (String) -> Unit,
    unit: IntervalUnit,
    onUnit: (IntervalUnit) -> Unit,
) = Options {
    OutlinedTextField(
        value = count,
        onValueChange = { input -> onCount(input.filter { it in '0'..'9' }.take(MAX_DIGITS)) },
        modifier = Modifier.widthIn(min = 80.dp, max = 96.dp),
        label = { Text(stringResource(R.string.tasks_interval_label)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.large,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
    )
    IntervalUnit.entries.forEach { option ->
        Choice(stringResource(option.label), selected = option == unit) { onUnit(option) }
    }
}

@Composable
private fun LastDoneOptions(today: LocalDate, lastDone: LocalDate, onPick: (LocalDate) -> Unit) = Options {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    val yesterday = today.minusDays(1)
    val isOther = lastDone != today && lastDone != yesterday
    Choice(stringResource(R.string.tasks_today), selected = lastDone == today) { onPick(today) }
    Choice(stringResource(R.string.tasks_yesterday), selected = lastDone == yesterday) { onPick(yesterday) }
    Choice(
        text = if (isOther) lastDone.asText() else stringResource(R.string.tasks_other_day),
        selected = isOther,
    ) { showCalendar = true }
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

/** Der Tag nach heute heißt wie in den Registerkarten nach dem Wochentag. */
@Composable
private fun FirstDueOptions(today: LocalDate, day: LocalDate, onPick: (LocalDate) -> Unit) = Options {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    val next = today.plusDays(1)
    val isOther = day != today && day != next
    Choice(stringResource(R.string.tasks_today), selected = day == today) { onPick(today) }
    Choice(next.weekday(), selected = day == next) { onPick(next) }
    Choice(
        text = if (isOther) dayText(day, today) else stringResource(R.string.tasks_other_day),
        selected = isOther,
    ) { showCalendar = true }
    if (showCalendar) {
        Calendar(
            selected = day,
            latest = null,
            onPick = {
                onPick(it)
                showCalendar = false
            },
            onClose = { showCalendar = false },
        )
    }
}

/** Bekannte Kategorien lassen sich antippen. Erst "Neu" zeigt ein Textfeld. */
@Composable
private fun CategoryOptions(known: List<String>, category: String, onChange: (String) -> Unit) = Options {
    val isKnown = { name: String -> name.equals(category.trim(), ignoreCase = true) }
    var typing by rememberSaveable { mutableStateOf(category.isNotBlank() && known.none(isKnown)) }
    known.forEach { name ->
        val selected = !typing && isKnown(name)
        Choice(name, selected) {
            typing = false
            onChange(if (selected) "" else name)
        }
    }
    Choice(stringResource(R.string.tasks_category_new), selected = typing) {
        typing = !typing
        onChange("")
    }
    if (typing) {
        val focus = remember { FocusRequester() }
        LaunchedEffect(Unit) { focus.requestFocus() }
        OutlinedTextField(
            value = category,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            label = { Text(stringResource(R.string.tasks_category_name)) },
            textStyle = MaterialTheme.typography.bodyLarge,
            shape = MaterialTheme.shapes.large,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
        )
    }
}

@Composable
private fun Options(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

private val IntervalUnit.label: Int
    get() = when (this) {
        IntervalUnit.DAYS -> R.string.tasks_unit_days
        IntervalUnit.WEEKS -> R.string.tasks_unit_weeks
        IntervalUnit.MONTHS -> R.string.tasks_unit_months
    }
