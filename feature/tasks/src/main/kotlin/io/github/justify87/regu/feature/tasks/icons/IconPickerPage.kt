package io.github.justify87.regu.feature.tasks.icons

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.IconTheme
import io.github.justify87.regu.core.domain.Motif
import io.github.justify87.regu.core.domain.Motifs
import io.github.justify87.regu.core.domain.searchMotifs
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.Choice
import io.github.justify87.regu.feature.tasks.PageTitle
import io.github.justify87.regu.feature.tasks.PaperFrame
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.edit.PlainField
import io.github.justify87.regu.core.designsystem.R as DesignR

/** So viele Vorschläge stehen neben "Ohne". */
private const val SUGGESTIONS = 4

/**
 * Icon suchen und wählen. Jedes Antippen gilt sofort, [onDone] führt nur zurück. [name] ist die Aufgabe oder Kategorie.
 * Ohne [color] ist es für eine Aufgabe: Dann ist alles einfarbig, und es gibt keine Farben zur Wahl.
 */
@Composable
internal fun IconPickerPage(
    name: String,
    icon: IconChoice?,
    style: IconStyle,
    onPick: (IconChoice?) -> Unit,
    onDone: () -> Unit,
    color: CategoryColor? = null,
    onColor: (CategoryColor) -> Unit = {},
) {
    var query by rememberSaveable { mutableStateOf("") }
    var theme by rememberSaveable { mutableStateOf<IconTheme?>(null) }
    val title = if (name.isBlank()) stringResource(R.string.tasks_icon_title) else stringResource(R.string.tasks_icon_title_for, name.trim())
    val focus = LocalFocusManager.current
    BackHandler(onBack = onDone)
    PaperFrame(
        name = title,
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onDone) },
        title = {
            PageTitle(title)
            SearchField(query) { query = it }
        },
        below = {
            Themes(theme.takeIf { query.isBlank() }, all = query.isBlank() && theme == null) {
                theme = it
                query = ""
                focus.clearFocus()
            }
        },
    ) {
        Column {
            Results(
                name = name,
                query = query,
                theme = theme,
                icon = icon,
                style = style,
                color = color,
                onPick = { motif ->
                    focus.clearFocus()
                    if (motif == null) onPick(null) else if (motif.id != icon?.motif) onPick(IconChoice(motif.id))
                },
                modifier = Modifier.weight(1f),
            )
            Foot(icon, style, color, onPick, onColor, onDone)
        }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    Row(
        modifier = Modifier.padding(top = 12.dp).fillMaxWidth().clip(CircleShape).background(RegisterColors.page).heightIn(min = 52.dp).padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(painterResource(DesignR.drawable.ic_search), null, tint = scheme.onSurface)
        PlainField(
            value = query,
            onChange = onChange,
            hint = stringResource(R.string.tasks_icon_search),
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurface,
            hintColor = scheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.weight(1f),
            imeAction = ImeAction.Done,
            onDone = { focus.clearFocus() },
        )
        if (query.isNotEmpty()) {
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
                BarIcon(DesignR.drawable.ic_close, stringResource(R.string.tasks_icon_search_clear)) { onChange("") }
            }
        }
    }
}

@Composable
private fun Themes(theme: IconTheme?, all: Boolean, onSelect: (IconTheme?) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Choice(stringResource(R.string.tasks_filter_all), all) { onSelect(null) }
        IconTheme.entries.forEach { Choice(stringResource(it.label), it == theme) { onSelect(it) } }
    }
}

@Composable
private fun Results(
    name: String,
    query: String,
    theme: IconTheme?,
    icon: IconChoice?,
    style: IconStyle,
    color: CategoryColor?,
    onPick: (Motif?) -> Unit,
    modifier: Modifier,
) {
    val suggested = remember(name) { searchMotifs(name).take(SUGGESTIONS) }
    val found = remember(query) { searchMotifs(query) }
    val grid = rememberSaveable(query, theme, saver = LazyGridState.Saver) { LazyGridState() } // Eine neue Auswahl beginnt oben.
    val wide = LocalDensity.current.fontScale > 1.3f
    val tile: @Composable (Motif) -> Unit = { motif ->
        val own = motif.id == icon?.motif
        MotifTile(
            motif = motif,
            style = icon?.style?.takeIf { own } ?: style,
            color = color?.let { if (own) it else motif.theme.color },
            name = motif.label,
            selected = own,
            onClick = { onPick(motif) },
            plainDisc = RegisterColors.group,
        )
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(64.dp),
        state = grid,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)).windowInsetsPadding(WindowInsets.ime),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (query.isNotBlank()) {
            if (found.isEmpty()) {
                heading { stringResource(R.string.tasks_icon_nothing, query.trim()) }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = stringResource(R.string.tasks_icon_nothing_explain),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                    )
                }
            } else {
                heading { pluralStringResource(R.plurals.tasks_icon_found, found.size, found.size) }
            }
            motifs(found.ifEmpty { Motifs.common }, "gefunden", tile)
            return@LazyVerticalGrid
        }
        if (theme == null) {
            heading { stringResource(if (suggested.isEmpty()) R.string.tasks_icon_choice else R.string.tasks_icon_suggested) }
            item(key = "ohne", span = { GridItemSpan(if (wide) 2 else 1) }) { Centered { NoneTile(wide, selected = icon == null) { onPick(null) } } }
            motifs(suggested, "passend", tile)
        }
        for (shown in IconTheme.entries) {
            if (theme != null && theme != shown) continue
            heading { stringResource(shown.label) }
            motifs(Motifs.all.filter { it.theme == shown }, "alle", tile)
        }
    }
}

private fun LazyGridScope.heading(text: @Composable () -> String) = item(span = { GridItemSpan(maxLineSpan) }, contentType = "Überschrift") {
    Text(
        text = text(),
        style = MaterialTheme.typography.titleMedium,
        color = RegisterColors.onBackdrop,
        modifier = Modifier.padding(start = 8.dp, top = 14.dp, bottom = 6.dp).semantics { heading() },
    )
}

private fun LazyGridScope.motifs(motifs: List<Motif>, part: String, tile: @Composable (Motif) -> Unit) =
    items(motifs, key = { "$part ${it.id}" }, contentType = { "Motiv" }) { Centered { tile(it) } }

@Composable
private fun Centered(content: @Composable () -> Unit) = Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { content() }

@Composable
private fun NoneTile(wide: Boolean, selected: Boolean, onClick: () -> Unit) {
    val description = stringResource(R.string.tasks_icon_none)
    Tile(RegisterColors.group, selected, onClick, Modifier.semantics { contentDescription = description }, width = if (wide) 108.dp else 52.dp) {
        Text(stringResource(R.string.tasks_icon_none_short), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
    }
}

/** Was gerade gewählt ist, mit allen Zeichnungen des Motivs. Verschwindet beim Tippen, damit die Treffer Platz haben. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Foot(
    icon: IconChoice?,
    style: IconStyle,
    color: CategoryColor?,
    onPick: (IconChoice?) -> Unit,
    onColor: (CategoryColor) -> Unit,
    onDone: () -> Unit,
) {
    if (WindowInsets.isImeVisible) return
    val motif = icon?.known
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RegisterColors.group)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .heightIn(max = (LocalConfiguration.current.screenHeightDp / 2).dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(motif?.label ?: stringResource(R.string.tasks_icon_none), style = MaterialTheme.typography.titleMedium)
                Explain(
                    when {
                        motif == null -> stringResource(if (color == null) R.string.tasks_icon_none_task else R.string.tasks_icon_none_category)
                        icon.style == null -> stringResource(R.string.tasks_icon_like_app, stringResource(motif.styleFor(style).label))
                        else -> stringResource(R.string.tasks_icon_own, stringResource(motif.styleFor(icon.style ?: style).label))
                    },
                )
            }
            Button(onClick = onDone, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.tasks_icon_done)) }
        }
        if (motif == null) return@Column
        if (motif.styles.size > 1) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconStyle.entries.filter { it in motif.styles }.forEach {
                    MotifTile(
                        motif = motif,
                        style = it,
                        color = color,
                        name = stringResource(it.label),
                        selected = it == motif.styleFor(icon.style ?: style),
                        onClick = { onPick(icon.copy(style = it.takeIf { icon.style != it })) },
                        plainDisc = RegisterColors.page,
                    )
                }
            }
        }
        if (color != null) {
            Explain(stringResource(R.string.tasks_icon_color, stringResource(color.label)))
            FlowRow {
                CategoryColor.entries.forEach {
                    val name = stringResource(it.label)
                    Tile(it.soft.disc, it == color, { onColor(it) }, Modifier.semantics { contentDescription = name }, size = 44.dp) {}
                }
            }
        }
    }
}

@Composable
private fun Explain(text: String) = Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
