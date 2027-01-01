package io.github.justify87.regu.feature.tasks.settings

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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.ChoiceSheet
import io.github.justify87.regu.feature.tasks.PageTitle
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.UndoSnackbarHost
import io.github.justify87.regu.feature.tasks.edit.CategoryNameField
import io.github.justify87.regu.core.designsystem.R as DesignR

@Composable
internal fun CategoriesRoute(onBack: () -> Unit, viewModel: CategoriesViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CategoriesScreen(state, viewModel::onAction, onBack)
}

/** Alle Kategorien auf einen Blick. Antippen öffnet Umbenennen und Entfernen. */
@Composable
internal fun CategoriesScreen(state: CategoriesUiState, onAction: (CategoriesAction) -> Unit, onBack: () -> Unit) {
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    val title = stringResource(R.string.tasks_categories)
    val ready = state as? CategoriesUiState.Ready
    PaperPage(
        name = title,
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onBack) },
        title = { PageTitle(title) },
        scroll = rememberScrollState(),
        snackbar = {
            if (ready != null) {
                UndoSnackbarHost(
                    lastStep = ready.lastStep,
                    onUndo = { onAction(CategoriesAction.Undo(it)) },
                    onExpired = { onAction(CategoriesAction.UndoExpired(it)) },
                    today = ready.today,
                )
            }
        },
    ) {
        if (ready == null) return@PaperPage
        if (ready.categories.isEmpty()) {
            Text(
                text = stringResource(R.string.tasks_categories_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp),
            )
        } else {
            Group {
                ready.categories.forEach { (name, count) ->
                    SettingLine(DesignR.drawable.ic_label, name, pluralStringResource(R.plurals.tasks_categories_count, count, count)) {
                        opened = name
                    }
                }
            }
        }
        opened?.let { name ->
            ChangeCategorySheet(name, ready.categories.keys - name, onAction, onClosed = { opened = null })
        }
    }
}

@Composable
private fun ChangeCategorySheet(name: String, others: Set<String>, onAction: (CategoriesAction) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_category_change), onClosed) { close ->
        CategoryNameField(
            name = name,
            onDone = {
                onAction(CategoriesAction.Rename(name, it))
                close()
            },
        ) { typed ->
            val same = others.find { it.equals(typed.trim(), ignoreCase = true) }
            if (same != null) {
                Text(
                    text = stringResource(R.string.tasks_category_merge, same),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            ChoiceRow(
                text = stringResource(R.string.tasks_category_remove),
                selected = false,
                onClick = {
                    onAction(CategoriesAction.Remove(name))
                    close()
                },
                modifier = Modifier.padding(top = 8.dp),
                icon = DesignR.drawable.ic_remove,
            )
        }
    }
