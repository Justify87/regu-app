package io.github.justify87.regu.feature.tasks.edit

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.PaperShape
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.designsystem.R as DesignR

/** So viel Platz bleibt am Ende frei, damit der Hauptknopf nichts verdeckt. */
private val ButtonRoom = 112.dp

/** Blauer Kopf mit großer Überschrift, darunter Papier, unten rechts der eine Hauptknopf, auch über der Tastatur. [name] hört nur die Vorlesehilfe. */
@Composable
internal fun PaperPage(
    name: String,
    bar: @Composable RowScope.() -> Unit,
    title: @Composable ColumnScope.() -> Unit,
    button: @Composable () -> Unit,
    scroll: ScrollState,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Surface gibt auch die Textfarbe vor, sonst wäre Text im Dunkeln schwarz auf schwarz.
    Surface(
        modifier = Modifier.fillMaxSize().semantics { paneTitle = name },
        color = RegisterColors.backdrop,
        contentColor = RegisterColors.onBackdrop,
    ) {
        val sides = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
        Box {
            Column {
                Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        content = bar,
                    )
                    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp), content = title)
                }
                Surface(Modifier.fillMaxWidth().weight(1f), shape = PaperShape, color = RegisterColors.page) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(sides)
                            // Über der Tastatur endet die Fläche, damit das Feld, in das getippt wird, sichtbar bleibt.
                            .windowInsetsPadding(WindowInsets.ime)
                            .verticalScroll(scroll)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                            .padding(top = 12.dp, bottom = ButtonRoom),
                        content = content,
                    )
                }
            }
            Box(Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp)) { button() }
        }
    }
}

@Composable
internal fun BarIcon(@DrawableRes icon: Int, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) { Icon(painterResource(icon), description) }
}

@Composable
internal fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 64.dp),
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Icon(painterResource(DesignR.drawable.ic_check), null)
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 10.dp))
    }
}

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
) {
    val scheme = MaterialTheme.colorScheme
    LineRow(icon, filled, modifier.clickable(role = Role.Button, onClick = onClick)) {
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
    LineRow(icon, filled = note.isNotBlank(), modifier = Modifier) {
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
private fun LineRow(@DrawableRes icon: Int, filled: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (filled) scheme.primaryContainer else scheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = if (filled) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
            )
        }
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
