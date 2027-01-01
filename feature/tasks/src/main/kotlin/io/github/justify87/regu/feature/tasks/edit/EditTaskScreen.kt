package io.github.justify87.regu.feature.tasks.edit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.firstDue
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.nextDateText
import io.github.justify87.regu.core.designsystem.R as DesignR
import java.time.LocalDate

private const val SHOWN_DATES = 3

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
 * Eine ganze Seite zum Anlegen und Bearbeiten. Beim Anlegen erscheint ein Schritt nach dem anderen, beim Bearbeiten
 * ist alles offen. [firstDue] ist der vorgeschlagene Tag für eine neue Aufgabe.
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
    var saved by rememberSaveable { mutableStateOf(loaded ?: TaskForm(ScheduleForm(firstDue))) }
    var form by rememberSaveable { mutableStateOf(saved) }
    var nameMissing by rememberSaveable { mutableStateOf(false) }
    var askDiscard by rememberSaveable { mutableStateOf(false) }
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
    val canSave = sameRule || plan?.next != null
    val close = { if (form.differsFrom(saved)) askDiscard = true else onClosed() }
    val proceed = {
        when {
            form.title.isBlank() -> nameMissing = true
            form.step != Step.DETAILS -> {
                focus.clearFocus()
                form = form.advance()
            }
            canSave -> {
                focus.clearFocus()
                onAction(EditTaskAction.Save(TaskInput(form.title, plan?.rule.takeIf { !sameRule }, form.category, form.note)))
            }
        }
    }

    BackHandler(enabled = form.differsFrom(saved)) { askDiscard = true }
    // Surface gibt auch die Textfarbe vor, sonst wäre der Titel im Dunkeln schwarz auf schwarz.
    Surface(Modifier.fillMaxSize(), color = RegisterColors.page) {
        Column {
            TopBar(isNew, close)
            Steps(
                form = form,
                state = state,
                isNew = isNew,
                firstDue = firstDue,
                nameMissing = nameMissing,
                onChange = {
                    if (it.title.isNotBlank()) nameMissing = false
                    form = it
                },
                onNameDone = { if (isNew && form.step == Step.NAME) proceed() else focus.clearFocus() },
                onOpenHistory = onOpenHistory,
                onDelete = { onAction(EditTaskAction.Delete) },
                modifier = Modifier.weight(1f),
            )
            Footer(
                plan = plan.takeIf { form.step == Step.DETAILS },
                noDates = form.step == Step.DETAILS && plan?.next == null,
                today = state.today,
                button = when {
                    form.step != Step.DETAILS -> R.string.tasks_next
                    isNew -> R.string.tasks_add
                    else -> R.string.tasks_save
                },
                enabled = form.step != Step.DETAILS || canSave,
                onClick = proceed,
            )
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

/** Eine Regel und ihr nächster Termin. Ohne [next] kommt keiner mehr. */
private data class Plan(val rule: Recurrence, val next: LocalDate?)

@Composable
private fun TopBar(isNew: Boolean, onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .heightIn(min = 56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(DesignR.drawable.ic_close), stringResource(R.string.tasks_close))
        }
        Text(
            text = stringResource(if (isNew) R.string.tasks_new else R.string.tasks_edit),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun Steps(
    form: TaskForm,
    state: EditTaskUiState.Ready,
    isNew: Boolean,
    firstDue: LocalDate,
    nameMissing: Boolean,
    onChange: (TaskForm) -> Unit,
    onNameDone: () -> Unit,
    onOpenHistory: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier,
) {
    val focus = LocalFocusManager.current
    // Jede Auswahl schließt die Tastatur, damit das Nächste zu sehen ist.
    val choose: (TaskForm) -> Unit = {
        focus.clearFocus()
        onChange(it)
    }
    val onSchedule: (ScheduleForm) -> Unit = { onChange(form.copy(schedule = it)) }
    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .verticalScroll(rememberScrollState())
            .padding(bottom = 12.dp),
    ) {
        NameAndNote(form, nameMissing, focusFirst = isNew, onChange = onChange, onNameDone = onNameDone)
        if (form.step == Step.NAME) Ideas(form.title, state.titles) { choose(it.fill(form)) }
        Appearing(form.step >= Step.CATEGORY) {
            CategoryStep(
                known = state.categories,
                category = form.category,
                step = form.step,
                onType = { onChange(form.copy(category = it)) },
                onPick = { choose(form.copy(category = it).reach(Step.START)) },
            )
        }
        Appearing(form.step >= Step.START) {
            StartStep(form.schedule, state.today, firstDue) { choose(form.copy(schedule = it).reach(Step.UNIT)) }
        }
        Appearing(form.step >= Step.UNIT) {
            RepeatCard(
                schedule = form.schedule,
                open = form.step == Step.DETAILS,
                onUnit = { choose(form.copy(schedule = form.schedule.withUnit(it)).reach(Step.DETAILS)) },
                onChange = onSchedule,
            )
        }
        if (!isNew) MoreActions(onOpenHistory, onDelete)
    }
}

/** Blendet einen Schritt ein und scrollt ihn ins Bild. Was beim Öffnen schon da ist, bleibt ruhig stehen. */
@Composable
private fun Appearing(visible: Boolean, content: @Composable () -> Unit) {
    val atOnce = remember { visible }
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(motion.defaultEffectsSpec()) +
            slideInVertically(motion.defaultSpatialSpec<IntOffset>()) { it / 2 },
        exit = ExitTransition.None,
    ) {
        val place = remember { BringIntoViewRequester() }
        LaunchedEffect(Unit) { if (!atOnce) place.show() }
        Column(Modifier.bringIntoViewRequester(place).padding(top = 10.dp)) { content() }
    }
}

/** Erst nach dem nächsten Bild steht die endgültige Größe fest. */
internal suspend fun BringIntoViewRequester.show() {
    withFrameNanos {}
    bringIntoView()
}

@Composable
private fun MoreActions(onOpenHistory: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(onClick = onOpenHistory, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.tasks_history_title), style = MaterialTheme.typography.titleSmall)
        }
        TextButton(
            onClick = onDelete,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.tasks_delete), style = MaterialTheme.typography.titleSmall)
        }
    }
}

/** Steht immer unten, auch über der Tastatur: was gespeichert wird und der eine Hauptknopf. */
@Composable
private fun Footer(plan: Plan?, noDates: Boolean, today: LocalDate, button: Int, enabled: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RegisterColors.backdrop)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (plan != null || noDates) {
            Column(Modifier.padding(bottom = 10.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
                if (plan != null) {
                    Text(ruleText(plan.rule), style = MaterialTheme.typography.titleMedium, color = RegisterColors.onBackdrop)
                }
                Text(
                    text = datesText(plan, today),
                    style = MaterialTheme.typography.bodyMedium,
                    color = RegisterColors.onBackdrop,
                )
            }
        }
        Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(button), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun datesText(plan: Plan?, today: LocalDate): String {
    val next = plan?.next ?: return stringResource(if (plan == null) R.string.tasks_no_dates else R.string.tasks_ended)
    val dates = remember(plan) { plan.rule.from(next).take(SHOWN_DATES + 1).toList() }
    val shown = dates.take(SHOWN_DATES).map { nextDateText(it, today) }.joinToString(" · ")
    return stringResource(R.string.tasks_next_dates, if (dates.size > SHOWN_DATES) "$shown …" else shown)
}

@Composable
private fun DiscardDialog(onDiscard: () -> Unit, onKeep: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(R.string.tasks_discard_title)) },
        confirmButton = { TextButton(onClick = onKeep) { Text(stringResource(R.string.tasks_keep_editing)) } },
        dismissButton = {
            TextButton(
                onClick = onDiscard,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text(stringResource(R.string.tasks_discard)) }
        },
    )
}
