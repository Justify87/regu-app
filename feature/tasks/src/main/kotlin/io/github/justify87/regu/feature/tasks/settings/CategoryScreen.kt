package io.github.justify87.regu.feature.tasks.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.MainButton
import io.github.justify87.regu.feature.tasks.PageSwitch
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.edit.DiscardDialog
import io.github.justify87.regu.feature.tasks.edit.ErrorText
import io.github.justify87.regu.feature.tasks.edit.InfoLine
import io.github.justify87.regu.feature.tasks.edit.PlainField
import io.github.justify87.regu.feature.tasks.icons.CategoryDisc
import io.github.justify87.regu.feature.tasks.icons.IconPickerPage
import io.github.justify87.regu.feature.tasks.icons.label
import io.github.justify87.regu.core.designsystem.R as DesignR

@Composable
internal fun CategoryRoute(name: String, onClosed: () -> Unit, viewModel: CategoriesViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ready = state as? CategoriesUiState.Ready ?: return
    CategoryScreen(name, ready, viewModel::onAction, onClosed)
}

/** Eine Kategorie ändern, aufgebaut wie die Seite einer Aufgabe. Erst der Knopf speichert, auch Icon und Farbe. */
@Composable
internal fun CategoryScreen(name: String, state: CategoriesUiState.Ready, onAction: (CategoriesAction) -> Unit, onClosed: () -> Unit) {
    val saved by rememberSaveable { mutableStateOf(state.icons.looks[name]) }
    var look by rememberSaveable { mutableStateOf(saved) }
    var typed by rememberSaveable { mutableStateOf(name) }
    var nameMissing by rememberSaveable { mutableStateOf(false) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val scroll = rememberScrollState()
    val changed = look != saved || typed.trim() != name
    val title = stringResource(R.string.tasks_category_change)

    BackHandler(enabled = changed) { askDiscard = true }
    PageSwitch(picking) { icons ->
        if (icons) {
            IconPickerPage(
                name = typed,
                icon = look?.icon,
                style = state.icons.style,
                onPick = { icon ->
                    // Die Farbe kommt zuerst vom Thema des Motivs und bleibt dann, bis sie jemand ändert.
                    look = icon?.let { CategoryLook(it, look?.color ?: it.known?.theme?.color ?: CategoryColor.BLUE) }
                },
                onDone = { picking = false },
                color = look?.color ?: CategoryColor.BLUE,
                onColor = { look = look?.copy(color = it) },
            )
            return@PageSwitch
        }
        PaperPage(
            name = title,
            bar = { BarIcon(DesignR.drawable.ic_close, stringResource(R.string.tasks_close)) { if (changed) askDiscard = true else onClosed() } },
            title = {
                PlainField(
                    value = typed,
                    onChange = {
                        typed = it
                        if (it.isNotBlank()) nameMissing = false
                    },
                    hint = stringResource(R.string.tasks_category_hint),
                    style = MaterialTheme.typography.titleLarge,
                    color = RegisterColors.onBackdrop,
                    hintColor = RegisterColors.onBackdrop,
                    maxLines = 2,
                    imeAction = ImeAction.Done,
                    onDone = { focus.clearFocus() },
                )
                if (nameMissing) ErrorText(stringResource(R.string.tasks_name_missing))
            },
            button = {
                MainButton(
                    text = stringResource(R.string.tasks_save),
                    onClick = {
                        if (typed.isBlank()) {
                            nameMissing = true
                        } else {
                            if (changed) onAction(CategoriesAction.Save(name, typed.trim(), look, newLook = look != saved))
                            onClosed()
                        }
                    },
                )
            },
            scroll = scroll,
        ) {
            val same = state.categories.keys.find { it != name && it.equals(typed.trim(), ignoreCase = true) }
            if (same != null) {
                Text(
                    text = stringResource(R.string.tasks_category_merge, same),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            InfoLine(
                icon = DesignR.drawable.ic_shapes,
                text = stringResource(R.string.tasks_icon_category),
                more = look?.icon?.known?.label,
                onClick = {
                    focus.clearFocus()
                    picking = true
                },
                start = { CategoryDisc(look, state.icons.style) },
            )
            InfoLine(
                icon = DesignR.drawable.ic_remove,
                text = stringResource(R.string.tasks_category_remove),
                onClick = {
                    onAction(CategoriesAction.Remove(name))
                    onClosed()
                },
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
