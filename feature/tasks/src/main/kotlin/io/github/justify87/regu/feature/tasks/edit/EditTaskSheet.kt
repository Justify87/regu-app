package io.github.justify87.regu.feature.tasks.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import io.github.justify87.regu.core.domain.Interval
import io.github.justify87.regu.core.domain.IntervalUnit
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.RoundButton
import io.github.justify87.regu.core.designsystem.R as DesignR
import java.time.LocalDate
import kotlinx.coroutines.launch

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
    (state as? EditTaskUiState.Ready)?.let {
        EditTaskSheet(isNew = taskId == null, firstDue ?: it.today, it, viewModel::onAction, onOpenHistory, onClosed)
    }
}

/**
 * Ein Blatt zum Anlegen und Bearbeiten. Mit ungespeicherten Änderungen fragt es vor dem Schließen nach.
 * [firstDue] ist der vorgeschlagene Tag für eine neue Aufgabe.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditTaskSheet(
    isNew: Boolean,
    firstDue: LocalDate,
    state: EditTaskUiState.Ready,
    onAction: (EditTaskAction) -> Unit,
    onOpenHistory: () -> Unit,
    onClosed: () -> Unit,
) {
    val task = state.task
    val before = remember { if (task == null) Interval(7, IntervalUnit.DAYS) else Interval.ofDays(task.intervalDays) }
    val categoryBefore = remember { task?.category.orEmpty() }
    val titleBefore = remember { task?.title.orEmpty() }
    var title by rememberSaveable { mutableStateOf(titleBefore) }
    var count by rememberSaveable { mutableStateOf(before.count.toString()) }
    var unit by rememberSaveable { mutableStateOf(before.unit) }
    // Noch nie erledigt: Der Tag ist der erste Termin. Sonst ist er die letzte Erledigung.
    val lastDone = task?.lastDone
    val dayBefore = lastDone ?: task?.firstDue ?: firstDue
    // Bleibt leer, solange niemand einen Tag wählt: Der Verlauf kann inzwischen einen neueren kennen.
    var pickedDay by rememberSaveable(lastDone == null) { mutableStateOf<LocalDate?>(null) }
    var category by rememberSaveable { mutableStateOf(categoryBefore) }

    val interval = count.toIntOrNull()?.takeIf { it > 0 }?.let { Interval(it, unit) }
    val day = pickedDay ?: dayBefore
    val changed = title != titleBefore || interval?.days != before.days ||
        day != dayBefore || category != categoryBefore
    val save = {
        if (title.isNotBlank() && interval != null) {
            val input = TaskInput(
                title = title,
                intervalDays = interval.days,
                lastDone = day.takeIf { lastDone != null },
                firstDue = if (lastDone == null) day else task.firstDue,
                category = category,
            )
            onAction(EditTaskAction.Save(input))
        }
    }

    val scope = rememberCoroutineScope()
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    // Das Blatt merkt sich beim Wegwischen den ersten Stand, darum fragt es hier den aktuellen ab.
    val unsaved by rememberUpdatedState(changed)
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val close: () -> Unit = {
        scope.launch { sheet.hide() }.invokeOnCompletion { onClosed() }
    }
    LaunchedEffect(state.finished) { if (state.finished) close() }

    // Das Blatt darf beim Wegwischen verschwinden. "Weiter bearbeiten" holt es samt Eingaben zurück.
    ModalBottomSheet(onDismissRequest = { if (unsaved) askDiscard = true else onClosed() }, sheetState = sheet) {
        SheetHeader(isNew, onClose = { if (changed) askDiscard = true else close() })
        // Nur die Angaben scrollen. Speichern bleibt darunter stehen, direkt über der Tastatur.
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TitleField(title, onChange = { title = it }, focusFirst = isNew, onDone = save)
            Details(
                interval = interval,
                count = count,
                onCount = { count = it },
                unit = unit,
                onUnit = { unit = it },
                today = state.today,
                day = day,
                isLastDone = lastDone != null,
                onDay = { pickedDay = it },
                categories = state.categories,
                category = category,
                onCategory = { category = it },
            )
        }
        Actions(
            canSave = title.isNotBlank() && interval != null,
            onSave = save,
            onOpenHistory = onOpenHistory.takeIf { !isNew },
            onDelete = { onAction(EditTaskAction.Delete) },
        )
    }

    if (askDiscard) {
        DiscardDialog(
            onDiscard = {
                askDiscard = false
                close()
            },
            onKeep = {
                askDiscard = false
                scope.launch { sheet.show() }
            },
        )
    }
}

@Composable
private fun SheetHeader(isNew: Boolean, onClose: () -> Unit) {
    Row(
        modifier = Modifier.padding(start = 20.dp, end = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(if (isNew) R.string.tasks_new else R.string.tasks_edit),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        RoundButton(DesignR.drawable.ic_close, stringResource(R.string.tasks_close), onClose)
    }
}

/** [onOpenHistory] fehlt beim Anlegen, dann gibt es auch nichts zu löschen. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.Actions(
    canSave: Boolean,
    onSave: () -> Unit,
    onOpenHistory: (() -> Unit)?,
    onDelete: () -> Unit,
) {
    Button(
        onClick = onSave,
        enabled = canSave,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).heightIn(min = 56.dp),
    ) {
        Text(stringResource(R.string.tasks_save), style = MaterialTheme.typography.titleMedium)
    }
    // Beim Tippen zählt nur Speichern, darum macht der Rest der Tastatur Platz.
    if (onOpenHistory != null && !WindowInsets.isImeVisible) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 12.dp),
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
                Icon(painterResource(DesignR.drawable.ic_delete), contentDescription = null)
                Text(
                    text = stringResource(R.string.tasks_delete),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun DiscardDialog(onDiscard: () -> Unit, onKeep: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(R.string.tasks_discard_title)) },
        confirmButton = { TextButton(onClick = onDiscard) { Text(stringResource(R.string.tasks_discard)) } },
        dismissButton = { TextButton(onClick = onKeep) { Text(stringResource(R.string.tasks_keep_editing)) } },
    )
}
