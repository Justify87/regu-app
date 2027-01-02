package io.github.justify87.regu.feature.tasks.edit

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.feature.tasks.IconCircle

/** Eine Angabe: Symbol im runden Feld und Klartext. Grau heißt, hier ist noch nichts eingestellt. */
@Composable
internal fun InfoLine(
    @DrawableRes icon: Int,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    more: String? = null,
    error: Boolean = false,
    start: @Composable () -> Unit = { IconCircle(icon, filled) },
) {
    val scheme = MaterialTheme.colorScheme
    LineRow(start, modifier.clickable(role = Role.Button, onClick = onClick)) {
        Column {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (error) scheme.error else if (filled) scheme.onSurface else scheme.onSurfaceVariant,
            )
            if (more != null) Text(more, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun NoteLine(@DrawableRes icon: Int, note: String, hint: String, onChange: (String) -> Unit) {
    LineRow({ IconCircle(icon, filled = note.isNotBlank()) }, Modifier) {
        PlainField(
            value = note,
            onChange = onChange,
            hint = hint,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            hintColor = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 6,
        )
    }
}

@Composable
private fun LineRow(start: @Composable () -> Unit, modifier: Modifier, content: @Composable () -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        start()
        content()
    }
}

/** Ein Feld ohne Rahmen, das mit dem Text wächst. Mit [imeAction] "Fertig" schließt die Eingabetaste ab. */
@Composable
internal fun PlainField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    style: TextStyle,
    color: Color,
    hintColor: Color,
    maxLines: Int,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Default,
    onDone: () -> Unit = {},
) {
    BasicTextField(
        value = value,
        onValueChange = { text ->
            val closes = imeAction != ImeAction.Default && '\n' in text
            onChange(if (closes) text.replace('\n', ' ') else text)
            if (closes) onDone()
        },
        modifier = modifier.fillMaxWidth(),
        textStyle = style.copy(color = color),
        cursorBrush = SolidColor(color),
        maxLines = maxLines,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        decorationBox = { field ->
            Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(hint, style = style, color = hintColor)
                field()
            }
        },
    )
}

@Composable
internal fun ErrorText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
