package io.github.justify87.regu.feature.tasks

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.DoneMark
import io.github.justify87.regu.core.designsystem.TaskLook
import io.github.justify87.regu.core.domain.Mark
import java.time.LocalDate
import io.github.justify87.regu.core.designsystem.R as DesignR

/** Offen: ein Ring. Blass: gerade nichts zu tun. Heute erledigt: gefüllte Form mit Haken, noch einmal antippen nimmt ihn zurück. */
@Composable
internal fun DoneButton(title: String, mark: Mark, look: TaskLook, onToggle: () -> Unit) {
    if (mark == Mark.PREVIEW || mark == Mark.ENDED) {
        val ended = mark == Mark.ENDED
        val description = stringResource(R.string.tasks_ended)
        Box(
            modifier = Modifier.size(48.dp).alpha(0.35f).semantics { if (ended) contentDescription = description },
            contentAlignment = Alignment.Center,
        ) { DoneMark(done = ended, look) }
        return
    }
    val done = mark == Mark.DONE
    val description = stringResource(if (done) R.string.tasks_is_done else R.string.tasks_do, title)
    val takeBack = stringResource(R.string.tasks_take_back)
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClickLabel = takeBack.takeIf { done }, onClick = {
                haptics.performHapticFeedback(if (done) HapticFeedbackType.ToggleOff else HapticFeedbackType.Confirm)
                onToggle()
            })
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        DoneMark(done, look)
    }
}

@Composable
internal fun BackButton(onBack: () -> Unit) =
    RoundButton(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onBack)

@Composable
internal fun RoundButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilledTonalIconButton(onClick = onClick, enabled = enabled, modifier = modifier.size(48.dp)) {
        Icon(painterResource(icon), description)
    }
}

/** Verändert beim Auswählen die Form, nicht nur die Farbe. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun Choice(text: String, selected: Boolean, start: (@Composable () -> Unit)? = null, onSelect: () -> Unit) {
    ToggleButton(
        checked = selected,
        onCheckedChange = { onSelect() },
        modifier = Modifier.heightIn(min = 48.dp),
    ) {
        if (start != null) Box(Modifier.padding(end = 8.dp)) { start() }
        Text(text)
    }
}

@Composable
internal fun UndoSnackbarHost(
    lastStep: LastStep?,
    onUndo: (LastStep) -> Unit,
    onExpired: (LastStep) -> Unit,
    today: LocalDate,
    host: SnackbarHostState = remember { SnackbarHostState() },
) {
    if (lastStep != null) {
        val message = when (lastStep) {
            is LastStep.Completion -> stringResource(R.string.tasks_done_message, lastStep.title)
            is LastStep.Backfill -> stringResource(R.string.tasks_backfilled_message, lastStep.day.asText())
            is LastStep.Deletion -> stringResource(R.string.tasks_deleted_message, lastStep.title)
            is LastStep.Category -> lastStep.to?.let { stringResource(R.string.tasks_category_renamed, lastStep.title, it) }
                ?: stringResource(R.string.tasks_category_removed, lastStep.title)
            is LastStep.Saved -> savedText(lastStep, today)
        }
        val undo = stringResource(R.string.tasks_undo)
        LaunchedEffect(lastStep) {
            val result = if (lastStep is LastStep.Saved) {
                host.showSnackbar(message, duration = SnackbarDuration.Short)
            } else {
                host.showSnackbar(message, undo, duration = SnackbarDuration.Long)
            }
            if (result == SnackbarResult.ActionPerformed) onUndo(lastStep) else onExpired(lastStep)
        }
    }
    SnackbarHost(host)
}

@Composable
private fun savedText(step: LastStep.Saved, today: LocalDate): String {
    val day = step.day?.let { startText(it, today) } ?: return stringResource(R.string.tasks_saved)
    return stringResource(if (step.isNew) R.string.tasks_added_message else R.string.tasks_saved_message, day)
}
