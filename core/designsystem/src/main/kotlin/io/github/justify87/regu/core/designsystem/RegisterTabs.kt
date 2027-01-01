package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Farben wie bei einem Karteikasten: Die gewählte Karte und die Seite darunter sind ein Stück Papier. */
object RegisterColors {
    val page: Color @Composable get() = MaterialTheme.colorScheme.surface
    val backdrop: Color @Composable get() = MaterialTheme.colorScheme.primaryContainer
    /** Fläche um zusammengehörige Zeilen, etwa in den Einstellungen. */
    val group: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainer
    val onBackdrop: Color @Composable get() = MaterialTheme.colorScheme.onPrimaryContainer
}

/** Die Seite unter einem Kopf ohne Registerkarten: oben rund. */
val PaperShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/** Fläche um zusammengehörige Zeilen auf dieser Seite. */
val GroupShape = RoundedCornerShape(24.dp)

private val Flare = 12.dp

/** Oben rund, unten nach außen geschwungen, damit die Karte weich in die Seite übergeht. */
private val TabShape = GenericShape { size, _ ->
    val r = size.height * 0.28f
    val (w, h) = size
    moveTo(0f, h)
    arcTo(Rect(-r, h - 2 * r, r, h), 90f, -90f, false)
    arcTo(Rect(r, 0f, 3 * r, 2 * r), 180f, 90f, false)
    arcTo(Rect(w - 3 * r, 0f, w - r, 2 * r), 270f, 90f, false)
    arcTo(Rect(w - r, h - 2 * r, w + r, h), 180f, -90f, false)
    close()
}

/** Registerkarten über einer Seite in [RegisterColors.page]. Die gewählte rückt immer ins Bild. */
@Composable
fun RegisterTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()).selectableGroup().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(-Flare), // Die Schwünge dürfen sich überlappen.
    ) {
        labels.forEachIndexed { index, label -> RegisterTab(label, index == selected) { onSelect(index) } }
    }
}

@Composable
private fun RegisterTab(label: String, selected: Boolean, onSelect: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val spec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val page = RegisterColors.page
    val container by animateColorAsState(if (selected) page else page.copy(alpha = 0f), spec, label = "Karte")
    val content by animateColorAsState(if (selected) scheme.onSurface else RegisterColors.onBackdrop, spec, label = "Name")
    val visible = remember { BringIntoViewRequester() }
    LaunchedEffect(selected) { if (selected) visible.bringIntoView() }
    Box(
        modifier = Modifier
            .bringIntoViewRequester(visible)
            .clip(TabShape)
            .background(container)
            .selectable(selected, role = Role.Tab, onClick = onSelect)
            .heightIn(min = 48.dp)
            .padding(horizontal = Flare + 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = content, maxLines = 1)
    }
}
