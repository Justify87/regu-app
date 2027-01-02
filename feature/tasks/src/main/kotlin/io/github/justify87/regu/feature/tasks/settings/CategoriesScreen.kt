package io.github.justify87.regu.feature.tasks.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.PageTitle
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.UndoSnackbarHost
import io.github.justify87.regu.feature.tasks.icons.CategoryDisc
import io.github.justify87.regu.core.designsystem.R as DesignR

@Composable
internal fun CategoriesRoute(onOpen: (String) -> Unit, onBack: () -> Unit, viewModel: CategoriesViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CategoriesScreen(state, viewModel::onAction, onOpen, onBack)
}

/** Alle Kategorien auf einen Blick. Antippen öffnet die Seite der Kategorie. */
@Composable
internal fun CategoriesScreen(state: CategoriesUiState, onAction: (CategoriesAction) -> Unit, onOpen: (String) -> Unit, onBack: () -> Unit) {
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
                    Line(
                        start = { CategoryDisc(ready.icons.looks[name], ready.icons.style) },
                        name = name,
                        below = pluralStringResource(R.plurals.tasks_categories_count, count, count),
                        modifier = Modifier.clickable(role = Role.Button) { onOpen(name) },
                    )
                }
            }
        }
    }
}
