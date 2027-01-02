package io.github.justify87.regu.feature.tasks.icons

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.core.designsystem.GroupShape
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Motifs
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.PageTitle
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import io.github.justify87.regu.core.designsystem.R as DesignR

/** `null`, solange die Einstellung noch geladen wird. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class IconStyleViewModel(private val settings: Settings) : ViewModel() {
    val uiState: StateFlow<IconStyle?> =
        settings.current.map { it.iconStyle }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onPick(style: IconStyle) {
        viewModelScope.launch { settings.change { it.copy(iconStyle = style) } }
    }
}

@Composable
internal fun IconStyleRoute(onBack: () -> Unit, viewModel: IconStyleViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    IconStyleScreen(state, viewModel::onPick, onBack)
}

private val Samples = listOf("Waschmaschine", "Hund", "Auto", "Zahn", "Kuchen").map(Motifs.byId::getValue)

@Composable
internal fun IconStyleScreen(now: IconStyle?, onPick: (IconStyle) -> Unit, onBack: () -> Unit) {
    val title = stringResource(R.string.tasks_icon_style)
    PaperPage(
        name = title,
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onBack) },
        title = { PageTitle(title) },
        scroll = rememberScrollState(),
    ) {
        Text(
            text = stringResource(R.string.tasks_icon_style_explain),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
        )
        if (now != null) IconStyle.entries.forEach { StyleCard(it, it == now) { onPick(it) } }
    }
}

@Composable
private fun StyleCard(style: IconStyle, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .fillMaxWidth()
            .clip(GroupShape)
            .background(RegisterColors.group)
            // Rahmen statt Farbfläche: Auf Blau wären die blauen Felder nicht zu sehen.
            .then(if (selected) Modifier.border(3.dp, scheme.primary, GroupShape) else Modifier)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.heightIn(min = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(style.label), style = MaterialTheme.typography.titleMedium, color = scheme.onSurface)
                Text(stringResource(style.explain), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
            }
            if (selected) Icon(painterResource(DesignR.drawable.ic_check), null, tint = scheme.primary)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Samples.forEach { Box { CategoryDisc(CategoryLook(IconChoice(it.id), it.theme.color), style, 48.dp) } }
        }
    }
}
