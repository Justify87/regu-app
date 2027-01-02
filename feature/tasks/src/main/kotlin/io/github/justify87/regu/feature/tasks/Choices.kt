package io.github.justify87.regu.feature.tasks

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.GroupShape
import io.github.justify87.regu.core.designsystem.PaperShape
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.feature.tasks.R
import kotlinx.coroutines.launch
import io.github.justify87.regu.core.designsystem.R as DesignR

/** [content] bekommt eine Funktion, die das Blatt nach unten gleiten lässt. Mit [room] wird es nie höher, und die Seite darüber bleibt klar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChoiceSheet(title: String, onClosed: () -> Unit, room: Dp? = null, content: @Composable ColumnScope.(close: () -> Unit) -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { state.hide() }.invokeOnCompletion { onClosed() } }
    ModalBottomSheet(
        onDismissRequest = onClosed,
        sheetState = state,
        shape = PaperShape,
        containerColor = RegisterColors.page,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = if (room == null) BottomSheetDefaults.ScrimColor else Color.Transparent,
        dragHandle = null,
    ) {
        // Begrenzt wird der Inhalt. Am Blatt selbst verschöbe die Grenze es vom unteren Rand weg.
        val limit = if (room == null) Modifier else Modifier.heightIn(max = room - WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
        Column(limit.verticalScroll(rememberScrollState()).padding(horizontal = 8.dp).padding(top = 12.dp, bottom = 16.dp)) {
            Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = RegisterColors.onBackdrop,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                BarIcon(DesignR.drawable.ic_close, stringResource(R.string.tasks_close), close)
            }
            content(close)
        }
    }
}

/** Gewählt: in der Farbe des Kopfes, mit Haken. [dot] zeigt davor eine Farbe, [start] etwas Eigenes, [below] steht erklärend darunter. */
@Composable
internal fun ChoiceRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    dot: Color? = null,
    below: String? = null,
    start: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(if (below == null) CircleShape else GroupShape)
            .background(if (selected) scheme.primaryContainer else RegisterColors.page)
            .selectable(selected, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (dot != null) Box(Modifier.size(32.dp).clip(CircleShape).background(dot))
        start?.invoke()
        Column(Modifier.weight(1f)) {
            val color = if (selected) scheme.onPrimaryContainer else scheme.onSurface
            Text(text, style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge, color = color)
            if (below != null) Text(below, style = MaterialTheme.typography.bodyLarge, color = if (selected) color else scheme.onSurfaceVariant)
        }
        val shown = if (selected) DesignR.drawable.ic_check else icon
        if (shown != null) {
            Icon(painterResource(shown), null, tint = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun ColumnScope.ApplyButton(onClick: () -> Unit) =
    MainButton(stringResource(R.string.tasks_pick), onClick, Modifier.align(Alignment.End).padding(top = 16.dp, end = 8.dp))
