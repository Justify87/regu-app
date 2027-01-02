package io.github.justify87.regu.feature.tasks.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.firstDue
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.Calendar
import io.github.justify87.regu.feature.tasks.IconCircle
import io.github.justify87.regu.feature.tasks.MainButton
import io.github.justify87.regu.feature.tasks.PageSwitch
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.icons.AppIcons
import io.github.justify87.regu.feature.tasks.icons.CategoryDisc
import io.github.justify87.regu.feature.tasks.icons.IconPickerPage
import io.github.justify87.regu.feature.tasks.icons.TaskIcon
import io.github.justify87.regu.feature.tasks.icons.label
import java.time.LocalDate
import io.github.justify87.regu.core.designsystem.R as DesignR

@Composable
internal fun EditTaskRoute(
    taskId: Long?,
    firstDue: LocalDate?,
    onOpenHistory: () -> Unit,
    onClosed: () -> Unit,
    viewModel: EditTaskViewModel =
        assistedMetroViewModel<EditTaskViewModel, EditTaskViewModel.Factory> { create(taskId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ready = state as? EditTaskUiState.Ready ?: return
    LaunchedEffect(ready.finished) { if (ready.finished) onClosed() }
    EditTaskScreen(ready, firstDue ?: ready.today, viewModel::onAction, onOpenHistory, onClosed)
}

/**
 * Eine ganze Seite zum Anlegen und Bearbeiten (D037, D038). Beim Anlegen ist die Auswahl des Rhythmus offen, beim
 * Bearbeiten steht er als Satz da. [firstDue] ist der vorgeschlagene Tag für eine neue Aufgabe.
 */
@Composable
internal fun EditTaskScreen(
    state: EditTaskUiState.Ready,
    firstDue: LocalDate,
    onAction: (EditTaskAction) -> Unit,
    onOpenHistory: () -> Unit,
    onClosed: () -> Unit,
) {
    val isNew = rememberSaveable { state.task == null }
    val loaded = remember(state.task) { state.task?.let { TaskForm.of(it, state.today) } }
    var saved by rememberSaveable { mutableStateOf(loaded ?: TaskForm.new(state.today, firstDue, state.readNames)) }
    var form by rememberSaveable { mutableStateOf(saved) }
    var nameMissing by rememberSaveable { mutableStateOf(false) }
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    // "Mehr Möglichkeiten" ändert erst beim Übernehmen etwas.
    var draft by rememberSaveable { mutableStateOf<ScheduleForm?>(null) }
    var pickingIcon by rememberSaveable { mutableStateOf(false) }
    var draftPart by rememberSaveable { mutableStateOf<MorePart?>(null) }
    val focus = LocalFocusManager.current

    // Ein im Verlauf nachgetragener Tag kann den Termin verschoben haben.
    if (loaded != null && loaded != saved) {
        form = form.refreshed(saved, loaded)
        saved = loaded
    }

    val sameRule = !isNew && form.schedule == saved.schedule
    val plan = if (sameRule && state.task != null) {
        Plan(state.task.rule, state.task.dueOn)
    } else {
        remember(form.schedule, state.task?.lastDone) { form.schedule.rule()?.let { Plan(it, it.firstDue(state.task?.lastDone)) } }
    }
    val changed = form != saved
    // Jede Auswahl schließt die Tastatur, damit alles zu sehen ist, und gilt ab dann statt des Namens.
    val choose: ((TaskForm) -> TaskForm) -> Unit = { change ->
        focus.clearFocus()
        form = change(form.settled())
    }

    BackHandler(enabled = changed) { askDiscard = true }
    val scroll = rememberScrollState()
    val focusedOnce = rememberSaveable { mutableStateOf(!isNew) }
    PageSwitch(if (pickingIcon) Page.ICON else if (draft != null) Page.MORE else Page.MAIN) { page ->
        when (page) {
            Page.MORE -> MorePage(
                schedule = draft ?: form.schedule,
                part = draftPart,
                onPart = { draftPart = it },
                onChange = { change -> draft = draft?.let(change) },
                onApply = {
                    draft?.let { chosen -> form = form.copy(schedule = chosen.copy(chosen = true)) }
                    draft = null
                },
                onBack = { draft = null },
            )
            Page.ICON -> IconPickerPage(form.title, form.icon, state.icons.style, { form = form.copy(icon = it) }, onDone = { pickingIcon = false })
            Page.MAIN -> PaperPage(
                name = stringResource(if (isNew) R.string.tasks_new else R.string.tasks_edit),
                bar = {
                    BarIcon(DesignR.drawable.ic_close, stringResource(R.string.tasks_close)) {
                        if (changed) askDiscard = true else onClosed()
                    }
                    if (!isNew) DeleteMenu { onAction(EditTaskAction.Delete) }
                },
                title = {
                    NameField(
                        title = form.title,
                        missing = nameMissing,
                        focusedOnce = focusedOnce.value,
                        onFocused = { focusedOnce.value = true },
                        onChange = {
                            if (it.isNotBlank()) nameMissing = false
                            form = form.named(it)
                        },
                        onLeave = { form = form.settled() },
                    )
                },
                button = {
                    MainButton(
                        text = stringResource(if (isNew) R.string.tasks_add else R.string.tasks_save),
                        onClick = {
                            if (form.title.isBlank()) {
                                nameMissing = true
                            } else if (sameRule || plan?.next != null) {
                                val input = form.settled()
                                focus.clearFocus()
                                onAction(EditTaskAction.Save(TaskInput(input.title, plan?.rule.takeIf { !sameRule }, input.category, input.note, input.icon)))
                            }
                        },
                    )
                },
                scroll = scroll,
            ) {
                Details(
                    form = form,
                    plan = plan,
                    categories = state.categories,
                    icons = state.icons,
                    isNew = isNew,
                    onNote = { form = form.copy(note = it) },
                    choose = choose,
                    onMore = { part ->
                        choose { it }
                        draftPart = part
                        draft = form.schedule
                    },
                    onIcon = {
                        choose { it }
                        pickingIcon = true
                    },
                    onOpenHistory = onOpenHistory,
                )
            }
        }
    }
    if (askDiscard) {
        DiscardDialog(
            onDiscard = {
                askDiscard = false
                onClosed()
            },
            onKeep = { askDiscard = false },
        )
    }
}

/** In der Reihenfolge, in der sie aufgehen. */
private enum class Page { MAIN, ICON, MORE }

/** Eine Regel und ihr nächster Termin. Ohne [next] kommt keiner mehr. */
internal data class Plan(val rule: Recurrence, val next: LocalDate?)

@Composable
private fun DeleteMenu(onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        BarIcon(DesignR.drawable.ic_more, stringResource(R.string.tasks_more)) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.tasks_delete), color = MaterialTheme.colorScheme.error) },
                onClick = {
                    open = false
                    onDelete()
                },
            )
        }
    }
}

/** Die Überschrift der Seite ist selbst das Eingabefeld. */
@Composable
private fun NameField(
    title: String,
    missing: Boolean,
    focusedOnce: Boolean,
    onFocused: () -> Unit,
    onChange: (String) -> Unit,
    onLeave: () -> Unit,
) {
    val requester = remember { FocusRequester() }
    val focus = LocalFocusManager.current
    // Nur beim ersten Öffnen, nicht nach dem Drehen des Handys.
    LaunchedEffect(missing) {
        if (!focusedOnce || missing) requester.requestFocus()
        onFocused()
    }
    var active by remember { mutableStateOf(false) }
    PlainField(
        value = title,
        onChange = onChange,
        hint = stringResource(R.string.tasks_name_label),
        style = MaterialTheme.typography.titleLarge,
        color = RegisterColors.onBackdrop,
        hintColor = RegisterColors.onBackdrop.copy(alpha = HINT_ALPHA),
        maxLines = 3,
        imeAction = ImeAction.Done,
        onDone = { focus.clearFocus() },
        modifier = Modifier.focusRequester(requester).onFocusChanged {
            if (active && !it.isFocused) onLeave()
            active = it.isFocused
        },
    )
    if (missing) ErrorText(stringResource(R.string.tasks_name_missing))
}

/** Auf dem Blau noch mindestens 4,5 zu 1. */
private const val HINT_ALPHA = 0.8f

@Composable
private fun Details(
    form: TaskForm,
    plan: Plan?,
    categories: List<String>,
    icons: AppIcons,
    isNew: Boolean,
    onNote: (String) -> Unit,
    choose: ((TaskForm) -> TaskForm) -> Unit,
    onMore: (MorePart?) -> Unit,
    onIcon: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val schedule = form.schedule
    var picking by rememberSaveable { mutableStateOf(isNew) }
    var sheet by rememberSaveable { mutableStateOf<Sheet?>(null) }
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    val reschedule: ((ScheduleForm) -> ScheduleForm) -> Unit = { change -> choose { it.copy(schedule = change(it.schedule)) } }
    val open = { chosen: Sheet ->
        choose { it }
        sheet = chosen
    }

    if (picking) {
        RhythmPicker(
            schedule = schedule,
            onDay = { onMore(if (schedule.byWeekday) MorePart.WEEKDAY else MorePart.DATE) },
            onNumber = { open(Sheet.NUMBER) },
            onChange = reschedule,
        )
    } else {
        val rule = plan?.rule
        InfoLine(DesignR.drawable.ic_repeat, if (rule == null) stringResource(R.string.tasks_no_dates) else ruleText(rule), { picking = true })
    }
    val next = plan?.next
    InfoLine(
        icon = DesignR.drawable.ic_calendar,
        text = when {
            plan == null -> stringResource(R.string.tasks_no_dates)
            next == null -> stringResource(R.string.tasks_ended)
            isNew -> firstText(next, schedule)
            else -> nextText(next, schedule.today)
        },
        more = if (plan != null && next != null && schedule.every > 1) afterwardsText(plan.rule, next, schedule.today) else null,
        error = plan == null,
        onClick = { open(Sheet.START) },
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
    InfoLine(
        icon = DesignR.drawable.ic_label,
        text = form.category.ifBlank { stringResource(R.string.tasks_category) },
        filled = form.category.isNotBlank(),
        onClick = { open(Sheet.CATEGORY) },
        start = { if (form.category.isBlank()) IconCircle(DesignR.drawable.ic_label, filled = false) else CategoryDisc(icons.looks[form.category], icons.style) },
    )
    IconLine(form.icon, icons.style, onIcon)
    NoteLine(DesignR.drawable.ic_note, form.note, stringResource(R.string.tasks_note_label), onNote)
    val extras = extrasText(schedule)
    InfoLine(
        icon = DesignR.drawable.ic_tune,
        text = extras ?: stringResource(R.string.tasks_extras),
        filled = extras != null,
        onClick = { onMore(null) },
    )
    if (!isNew) InfoLine(DesignR.drawable.ic_history, stringResource(R.string.tasks_history_title), onOpenHistory)

    val closed = { sheet = null }
    when (sheet) {
        Sheet.NUMBER -> NumberSheet(schedule, onPick = { number -> reschedule { it.withEvery(number) } }, closed)
        Sheet.START -> StartSheet(
            schedule = schedule,
            current = next,
            title = stringResource(if (isNew) R.string.tasks_start_title else R.string.tasks_next_title),
            onPick = { day -> reschedule { it.withStart(day) } },
            onCalendar = {
                sheet = null
                showCalendar = true
            },
            onClosed = closed,
        )
        Sheet.CATEGORY -> CategorySheet(categories, icons, form.category, onPick = { name -> choose { it.copy(category = name) } }, closed)
        null -> Unit
    }
    if (showCalendar) {
        Calendar(
            selected = next,
            latest = null,
            fits = schedule::fits,
            onPick = { day ->
                showCalendar = false
                reschedule { it.withStart(day) }
            },
            onClose = { showCalendar = false },
        )
    }
}

/** Zeigt das Icon so, wie es auf der Aufgabe steht. */
@Composable
private fun IconLine(icon: IconChoice?, style: IconStyle, onClick: () -> Unit) {
    val motif = icon?.known
    InfoLine(
        icon = DesignR.drawable.ic_shapes,
        text = motif?.label ?: stringResource(R.string.tasks_icon),
        filled = motif != null,
        onClick = onClick,
        start = { if (motif == null) IconCircle(DesignR.drawable.ic_shapes, filled = false) else IconCircle { TaskIcon(icon, style, it) } },
    )
}

@Composable
internal fun DiscardDialog(onDiscard: () -> Unit, onKeep: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(R.string.tasks_discard_title), style = MaterialTheme.typography.titleLarge) },
        confirmButton = { TextButton(onClick = onKeep) { Text(stringResource(R.string.tasks_keep_editing)) } },
        dismissButton = {
            TextButton(
                onClick = onDiscard,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text(stringResource(R.string.tasks_discard)) }
        },
    )
}
