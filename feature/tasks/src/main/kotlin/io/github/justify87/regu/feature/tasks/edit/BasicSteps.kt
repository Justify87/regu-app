package io.github.justify87.regu.feature.tasks.edit

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.OptionChip
import io.github.justify87.regu.core.designsystem.OptionLook
import io.github.justify87.regu.core.designsystem.OptionState
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.feature.tasks.Calendar
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.startText
import java.time.LocalDate
import java.time.Month
import java.time.temporal.ChronoUnit

/** Name und Notiz in einem Block, damit sie zusammengehörig wirken und wenig Platz brauchen. */
@Composable
internal fun NameAndNote(
    form: TaskForm,
    nameMissing: Boolean,
    focusFirst: Boolean,
    onChange: (TaskForm) -> Unit,
    onNameDone: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    // Nur beim ersten Öffnen, nicht nach dem Drehen des Handys.
    var focused by rememberSaveable { mutableStateOf(!focusFirst) }
    LaunchedEffect(nameMissing) {
        if (!focused || nameMissing) focus.requestFocus()
        focused = true
    }
    var active by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .onFocusChanged { active = it.hasFocus }
            .clip(MaterialTheme.shapes.large)
            .background(scheme.surfaceContainerHigh)
            .border(2.dp, if (active) scheme.primary else Color.Transparent, MaterialTheme.shapes.large),
    ) {
        PlainField(
            value = form.title,
            onChange = { onChange(form.copy(title = it)) },
            hint = stringResource(R.string.tasks_name_label),
            style = MaterialTheme.typography.titleLarge,
            minHeight = 56.dp,
            imeAction = if (focusFirst) ImeAction.Next else ImeAction.Done,
            onDone = onNameDone,
            modifier = Modifier.focusRequester(focus),
        )
        HorizontalDivider(color = scheme.surface)
        PlainField(
            value = form.note,
            onChange = { onChange(form.copy(note = it)) },
            hint = stringResource(R.string.tasks_note_label),
            style = MaterialTheme.typography.bodyMedium,
            minHeight = 48.dp,
            maxLines = 4,
        )
    }
    if (nameMissing) {
        Text(
            text = stringResource(R.string.tasks_name_missing),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.error,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

/** Ein Feld ohne eigenen Rahmen. Mit [maxLines] über 1 wächst es mit und macht beim Bestätigen eine neue Zeile. */
@Composable
private fun PlainField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    style: TextStyle,
    minHeight: Dp,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    imeAction: ImeAction = ImeAction.Default,
    onDone: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    BasicTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = style.copy(color = scheme.onSurface),
        cursorBrush = SolidColor(scheme.primary),
        singleLine = maxLines == 1,
        maxLines = maxLines,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = imeAction),
        keyboardActions = KeyboardActions(onNext = { onDone() }, onDone = { onDone() }),
        decorationBox = { field ->
            Box(
                modifier = Modifier.heightIn(min = minHeight).padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) Text(hint, style = style, color = scheme.onSurfaceVariant)
                field()
            }
        },
    )
}

/** Füllt mit einem Tipp alles aus. Danach lässt sich jede Angabe noch ändern. */
internal enum class Idea(
    @param:StringRes val title: Int,
    val unit: RepeatUnit,
    val every: Int,
    @param:StringRes val category: Int?,
    val months: Set<Month> = emptySet(),
) {
    BATHROOM(R.string.tasks_idea_bathroom, RepeatUnit.WEEK, 1, R.string.tasks_category_home),
    RUBBISH(R.string.tasks_idea_rubbish, RepeatUnit.WEEK, 1, R.string.tasks_category_home),
    FLOWERS(R.string.tasks_idea_flowers, RepeatUnit.DAY, 3, R.string.tasks_category_home),
    BEDDING(R.string.tasks_idea_bedding, RepeatUnit.WEEK, 2, R.string.tasks_category_home),
    LAWN(
        R.string.tasks_idea_lawn, RepeatUnit.WEEK, 2, R.string.tasks_category_garden,
        Month.entries.filter { it in Month.APRIL..Month.OCTOBER }.toSet(),
    ),
    TYRES(R.string.tasks_idea_tyres, RepeatUnit.MONTH, 1, R.string.tasks_category_car),
    DENTIST(R.string.tasks_idea_dentist, RepeatUnit.MONTH, 6, R.string.tasks_category_health),
    TAXES(R.string.tasks_idea_taxes, RepeatUnit.YEAR, 1, null),
}

internal class FilledIdea(private val idea: Idea, private val title: String, private val category: String) {
    fun fill(form: TaskForm) = form.copy(
        title = title,
        category = category,
        schedule = form.schedule.copy(picked = true).withUnit(idea.unit).withEvery(idea.every).copy(months = idea.months),
        step = Step.DETAILS,
    )
}

/** Nur was es noch nicht gibt und zum Getippten passt. */
@Composable
internal fun Ideas(typed: String, taken: Set<String>, onPick: (FilledIdea) -> Unit) {
    ScrollingRow(Modifier.padding(top = 10.dp)) {
        Idea.entries.forEach { idea ->
            val title = stringResource(idea.title)
            val category = idea.category?.let { stringResource(it) }.orEmpty()
            if (title !in taken && title.contains(typed.trim(), ignoreCase = true)) {
                OptionChip(
                    text = title,
                    state = OptionState.PLAIN,
                    look = OptionLook.OUTLINED,
                    onClick = { onPick(FilledIdea(idea, title, category)) },
                )
            }
        }
    }
}

@Composable
private fun ScrollingRow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        content()
    }
}

/** So viele Kategorien stehen mindestens zur Wahl, notfalls gängige Vorschläge. */
private const val MIN_CATEGORIES = 4

/** Noch einmal antippen wählt ab. "Neu" steht fest am Rand, damit es nie aus dem Bild rutscht. */
@Composable
internal fun CategoryStep(
    known: List<String>,
    category: String,
    step: Step,
    onType: (String) -> Unit,
    onPick: (String) -> Unit,
) {
    // Geht es weiter, ist das Textfeld wieder zu.
    var typing by rememberSaveable(step) { mutableStateOf(false) }
    val common = listOf(
        R.string.tasks_category_home, R.string.tasks_category_car, R.string.tasks_category_garden, R.string.tasks_category_health,
    ).map { stringResource(it) }
    val own = known + listOf(category).filter { !typing && it.isNotBlank() && it !in known && it !in common }
    val shown = own + common.filter { it !in own }.take((MIN_CATEGORIES - own.size).coerceAtLeast(0)) +
        common.filter { it == category && it !in own }
    Row(Modifier.fillMaxWidth().padding(end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        ScrollingRow(Modifier.weight(1f, fill = false)) {
            shown.distinct().forEach { name ->
                val selected = !typing && name == category
                OptionChip(name, if (selected) OptionState.SELECTED else OptionState.PLAIN, onClick = {
                    typing = false
                    onPick(if (selected) "" else name)
                })
            }
        }
        OptionChip(
            text = stringResource(R.string.tasks_category_new),
            state = if (typing) OptionState.SELECTED else OptionState.PLAIN,
            look = OptionLook.OUTLINED,
            onClick = {
                typing = !typing
                if (typing) onType("")
            },
        )
    }
    if (typing) {
        NewCategory(category, onType) {
            typing = false
            onPick(category.trim())
        }
    }
}

/** Gilt schon beim Tippen, auch wenn niemand die Eingabetaste drückt. */
@Composable
private fun NewCategory(name: String, onType: (String) -> Unit, onDone: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = name,
        onValueChange = onType,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 2.dp).focusRequester(focus),
        label = { Text(stringResource(R.string.tasks_category_name)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.large,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

/** Heute, der Tag der offenen Registerkarte (sonst morgen) und jeder andere über den Kalender. */
@Composable
internal fun StartStep(schedule: ScheduleForm, today: LocalDate, firstDue: LocalDate, onChange: (ScheduleForm) -> Unit) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    val quick = listOf(today, if (firstDue == today) today.plus(1, ChronoUnit.DAYS) else firstDue)
    val isOther = schedule.start !in quick
    ScrollingRow {
        quick.forEach { day ->
            OptionChip(
                text = stringResource(R.string.tasks_from, startText(day, today)),
                state = when {
                    day != schedule.start -> OptionState.PLAIN
                    schedule.picked -> OptionState.SELECTED
                    else -> OptionState.SUGGESTED
                },
                description = stringResource(R.string.tasks_suggestion).takeIf { day == schedule.start && !schedule.picked },
                onClick = { onChange(schedule.withStart(day)) },
            )
        }
        OptionChip(
            text = if (isOther) stringResource(R.string.tasks_from, startText(schedule.start, today))
            else stringResource(R.string.tasks_from_date),
            state = if (isOther) OptionState.SELECTED else OptionState.PLAIN,
            onClick = { showCalendar = true },
        )
    }
    if (showCalendar) {
        Calendar(
            selected = schedule.start,
            latest = null,
            onPick = {
                showCalendar = false
                onChange(schedule.withStart(it))
            },
            onClose = { showCalendar = false },
        )
    }
}
