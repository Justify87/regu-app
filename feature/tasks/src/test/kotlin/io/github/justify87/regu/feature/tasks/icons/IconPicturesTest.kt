package io.github.justify87.regu.feature.tasks.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import io.github.justify87.regu.core.domain.CategoryColor
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.IconChoice
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.feature.tasks.PicturesTest
import io.github.justify87.regu.feature.tasks.settings.CategoriesScreen
import io.github.justify87.regu.feature.tasks.settings.CategoriesUiState
import io.github.justify87.regu.feature.tasks.settings.CategoryScreen
import java.time.LocalDate
import org.junit.Test

class IconPicturesTest(look: String) : PicturesTest(look) {
    @Composable
    private fun ForTask(icon: IconChoice?, style: IconStyle = IconStyle.STRONG) = IconPickerPage("Bad putzen", icon, style, {}, {})

    private val looks = mapOf(
        "Auto" to CategoryLook(IconChoice("Auto"), CategoryColor.GREY),
        "Garten" to CategoryLook(IconChoice("Blume"), CategoryColor.GREEN),
        "Haushalt" to CategoryLook(IconChoice("Besen"), CategoryColor.BLUE),
        "Küche" to CategoryLook(IconChoice("Topf"), CategoryColor.TURQUOISE),
        "Sport" to CategoryLook(IconChoice("Hantel"), CategoryColor.VIOLET),
        "Tiere" to CategoryLook(IconChoice("Pfote"), CategoryColor.PINK),
    )

    private fun categories(style: IconStyle) = CategoriesUiState.Ready(
        LocalDate.of(2027, 1, 1), (looks.keys + "Papier").associateWith { it.length - 2 }, null, AppIcons(style, looks),
    )

    @Test
    fun auswahlOhne() = show("icon-auswahl-ohne") { ForTask(null) }

    @Test
    fun auswahlEigenerStil() = show("icon-auswahl-stil") { ForTask(IconChoice("Dusche", IconStyle.DUOTONE)) }

    @Test
    fun auswahlBunt() = show("icon-auswahl-bunt") { ForTask(IconChoice("Dusche"), IconStyle.COLORFUL) }

    @Test
    fun auswahlKategorie() = show("icon-auswahl-kategorie") {
        IconPickerPage("Haushalt", IconChoice("Besen"), IconStyle.STRONG, {}, {}, CategoryColor.VIOLET)
    }

    @Test
    fun auswahlKategorieBunt() = show("icon-auswahl-kategorie-bunt") {
        IconPickerPage("Haushalt", IconChoice("Besen"), IconStyle.COLORFUL, {}, {}, CategoryColor.BLUE)
    }

    @Test
    fun suche() = show("icon-suche", before = { onNode(hasSetTextAction()).performTextInput("gassi gehen") }) { ForTask(null) }

    @Test
    fun nichtsGefunden() = show("icon-suche-nichts", before = { onNode(hasSetTextAction()).performTextInput("xqzwvk") }) { ForTask(null) }

    @Test
    fun stile() = show("icon-stile") { IconStyleScreen(IconStyle.STRONG, {}, {}) }

    @Test
    fun kategorien() = show("kategorien-icons") { CategoriesScreen(categories(IconStyle.STRONG), {}, {}, {}) }

    @Test
    fun kategorienBunt() = show("kategorien-bunt") { CategoriesScreen(categories(IconStyle.COLORFUL), {}, {}, {}) }

    @Test
    fun kategorie() = show("kategorie-aendern") { CategoryScreen("Haushalt", categories(IconStyle.STRONG), {}, {}) }
}
