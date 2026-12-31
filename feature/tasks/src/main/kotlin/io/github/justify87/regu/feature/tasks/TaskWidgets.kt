package io.github.justify87.regu.feature.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.UrgencyColors
import io.github.justify87.regu.core.designsystem.R as DesignR

/** Offen: ein Ring. Heute erledigt: gefüllte Form mit Haken. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DoneButton(title: String, done: Boolean, colors: UrgencyColors, onDone: () -> Unit) {
    val description = stringResource(if (done) R.string.tasks_is_done else R.string.tasks_do, title)
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .clickable(enabled = !done, role = Role.Button, onClick = onDone)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Box(
                modifier = Modifier.size(34.dp).background(colors.content, MaterialShapes.Cookie9Sided.toShape()),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(DesignR.drawable.ic_check),
                    contentDescription = null,
                    tint = colors.container,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            Box(Modifier.size(30.dp).border(3.5.dp, colors.content, CircleShape))
        }
    }
}

@Composable
internal fun BackButton(onBack: () -> Unit) {
    FilledTonalIconButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp).size(48.dp)) {
        Icon(painterResource(DesignR.drawable.ic_back), stringResource(R.string.tasks_back))
    }
}

@Composable
internal fun UndoSnackbarHost(
    undoable: UndoableCompletion?,
    onUndo: (UndoableCompletion) -> Unit,
    onExpired: (UndoableCompletion) -> Unit,
) {
    val host = remember { SnackbarHostState() }
    if (undoable != null) {
        val message = stringResource(R.string.tasks_done_message, undoable.title)
        val undo = stringResource(R.string.tasks_undo)
        LaunchedEffect(undoable) {
            val result = host.showSnackbar(message, undo, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) onUndo(undoable) else onExpired(undoable)
        }
    }
    SnackbarHost(host)
}
