package io.github.justify87.regu.feature.tasks.icons

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.DrawingStyle
import io.github.justify87.regu.core.designsystem.MotifDrawing
import io.github.justify87.regu.core.designsystem.SoftColor
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.IconTheme
import io.github.justify87.regu.core.domain.Motif
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.core.designsystem.R as DesignR

/** Was eine Seite braucht, um Icons zu zeigen: den Stil der App und das Aussehen der Kategorien, je Name. */
data class AppIcons(val style: IconStyle = IconStyle.STRONG, val looks: Map<String, CategoryLook> = emptyMap())

/** Auf und bei Aufgaben: immer einfarbig. Kennt Regu das Motiv nicht, bleibt die Stelle frei. */
@Composable
internal fun TaskIcon(icon: IconChoice?, style: IconStyle, tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    val motif = icon?.known
    if (motif == null) Box(modifier.size(size)) else MotifDrawing(motif.id, motif.drawing(icon.style ?: style, plain = true), tint, size, modifier)
}

/** Das runde Feld einer Kategorie. Ohne Icon zeigt es ein Etikett. */
@Composable
internal fun CategoryDisc(look: CategoryLook?, style: IconStyle, size: Dp = 40.dp) {
    val motif = look?.icon?.known
    val color = look?.color ?: CategoryColor.BLUE
    Box(Modifier.size(size).clip(CircleShape).background(motif.disc(look?.icon?.style ?: style, color)), contentAlignment = Alignment.Center) {
        if (motif == null) {
            Icon(painterResource(DesignR.drawable.ic_label), null, Modifier.size(size * 0.6f), tint = color.soft.ink)
        } else {
            MotifDrawing(motif.id, motif.drawing(look.icon.style ?: style), color.soft.ink, size * 0.6f)
        }
    }
}

/** Ein Motiv zum Antippen. Ohne [color] einfarbig, wie auf der Aufgabe. Gewählt wird es eckiger und bekommt einen Rahmen. */
@Composable
internal fun MotifTile(motif: Motif, style: IconStyle, color: CategoryColor?, name: String, selected: Boolean, onClick: () -> Unit, plainDisc: Color) {
    val disc = if (color == null) plainDisc else motif.disc(style, color)
    Tile(disc, selected, onClick, Modifier.semantics { contentDescription = name }) {
        MotifDrawing(motif.id, motif.drawing(style, plain = color == null), color?.soft?.ink ?: MaterialTheme.colorScheme.onSurface, 28.dp)
    }
}

@Composable
internal fun Tile(disc: Color, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 52.dp, width: Dp = size, content: @Composable BoxScope.() -> Unit) {
    val corner by animateDpAsState(if (selected) 16.dp else size / 2, MaterialTheme.motionScheme.fastSpatialSpec(), label = "Form")
    val shape = RoundedCornerShape(corner.coerceAtLeast(0.dp))
    // Der Rahmen liegt außen, mit etwas Luft zum Feld.
    val frame = if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(corner.coerceAtLeast(0.dp) + 5.dp)) else Modifier
    Box(
        modifier = frame.padding(5.dp).size(width, size).clip(shape).background(disc).selectable(selected, role = Role.Button, onClick = onClick).then(modifier),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

internal fun Motif.drawing(wanted: IconStyle, plain: Boolean = false) = when (styleFor(wanted)) {
    IconStyle.STRONG -> DrawingStyle.STRONG
    IconStyle.COLORFUL -> if (plain) DrawingStyle.COLORFUL_PLAIN else DrawingStyle.COLORFUL
    IconStyle.DUOTONE -> DrawingStyle.DUOTONE
    IconStyle.CLEAR -> DrawingStyle.CLEAR
}

@Composable
private fun Motif?.disc(wanted: IconStyle, color: CategoryColor) =
    if (this?.styleFor(wanted) == IconStyle.COLORFUL) color.soft.paleDisc else color.soft.disc

/** Die Namen der Motive stehen im Katalog, damit sie beim Suchen und Anzeigen dieselben sind. */
internal val Motif.label: String
    @Composable get() = if (LocalConfiguration.current.locales[0].language == "de") id else english

internal val CategoryColor.soft: SoftColor
    get() = when (this) {
        CategoryColor.BLUE -> SoftColor.BLUE
        CategoryColor.TURQUOISE -> SoftColor.TURQUOISE
        CategoryColor.GREEN -> SoftColor.GREEN
        CategoryColor.VIOLET -> SoftColor.VIOLET
        CategoryColor.PINK -> SoftColor.PINK
        CategoryColor.GREY -> SoftColor.GREY
    }

internal val CategoryColor.label: Int
    get() = when (this) {
        CategoryColor.BLUE -> R.string.tasks_icon_blue
        CategoryColor.TURQUOISE -> R.string.tasks_color_turquoise
        CategoryColor.GREEN -> R.string.tasks_color_green
        CategoryColor.VIOLET -> R.string.tasks_color_violet
        CategoryColor.PINK -> R.string.tasks_icon_pink
        CategoryColor.GREY -> R.string.tasks_color_grey
    }

internal val IconStyle.label: Int
    get() = when (this) {
        IconStyle.STRONG -> R.string.tasks_icon_strong
        IconStyle.COLORFUL -> R.string.tasks_icon_colorful
        IconStyle.DUOTONE -> R.string.tasks_icon_duotone
        IconStyle.CLEAR -> R.string.tasks_icon_clear
    }

internal val IconStyle.explain: Int
    get() = when (this) {
        IconStyle.STRONG -> R.string.tasks_icon_strong_explain
        IconStyle.COLORFUL -> R.string.tasks_icon_colorful_explain
        IconStyle.DUOTONE -> R.string.tasks_icon_duotone_explain
        IconStyle.CLEAR -> R.string.tasks_icon_clear_explain
    }

internal val IconTheme.label: Int
    get() = when (this) {
        IconTheme.CLEANING -> R.string.tasks_icon_theme_cleaning
        IconTheme.KITCHEN -> R.string.tasks_icon_theme_kitchen
        IconTheme.HOME -> R.string.tasks_icon_theme_home
        IconTheme.GARDEN -> R.string.tasks_icon_theme_garden
        IconTheme.ANIMALS -> R.string.tasks_icon_theme_animals
        IconTheme.BODY -> R.string.tasks_icon_theme_body
        IconTheme.HEALTH -> R.string.tasks_icon_theme_health
        IconTheme.SPORT -> R.string.tasks_icon_theme_sport
        IconTheme.TRAVEL -> R.string.tasks_icon_theme_travel
        IconTheme.MONEY -> R.string.tasks_icon_theme_money
        IconTheme.TECH -> R.string.tasks_icon_theme_tech
        IconTheme.FAMILY -> R.string.tasks_icon_theme_family
        IconTheme.GENERAL -> R.string.tasks_icon_theme_general
    }
