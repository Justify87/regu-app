package io.github.justify87.regu.feature.tasks.colors

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.Strength
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.feature.tasks.PicturesTest
import org.junit.Assert.assertTrue
import org.junit.Test
import org.robolectric.annotation.Config

class TaskColorsPicturesTest(look: String) : PicturesTest(look) {
    private val traffic = TaskColors(Palette.TRAFFIC, lastAfter = 8)

    private fun show(name: String, colors: TaskColors, open: String? = null, scrollTo: String? = null) =
        show(name, open, scrollTo) { TaskColorsScreen(TaskColorsUiState.Ready(colors), {}, {}) }

    @Test
    fun farben() = show("farben", TaskColors())

    @Test
    fun farbenEnde() = show("farben-ende", TaskColors(done = Shade(0.8f, 0.1f, 150f)), scrollTo = "Heute Erledigtes")

    @Test
    fun ampel() = show("farben-ampel", traffic)

    @Test
    fun blauOrangeNurKreis() = show("farben-kreis", TaskColors(Palette.BLUE_ORANGE, place = ColorPlace.RING))

    @Test
    fun abendrotKraeftigLangsam() = show("farben-abendrot", TaskColors(Palette.SUNSET, lastAfter = 21, strength = Strength.STRONG))

    @Test
    fun einTonZart() = show("farben-ein-ton", TaskColors(Palette.ONE_TONE, strength = Strength.SOFT))

    @Test
    fun farbeWaehlen() = show("farben-waehlen", traffic, open = "Ab 3 Tagen zu spät")

    @Test
    fun erledigtesFaerben() = show("farben-erledigt", TaskColors(done = Shade(0.8f, 0.1f, 150f)), open = "Heute Erledigtes")

    @Test
    fun rechnen() = show("farben-rechnen", TaskColors(), open = "Gerechnet")

    @Test
    @Config(qualifiers = "de-w800dp-h380dp-xhdpi")
    fun quer() = show("farben-quer", traffic)

    @Test
    @Config(qualifiers = "de-w360dp-h640dp-xhdpi")
    fun kleinesHandy() {
        show("farben-klein", traffic, open = "Ab 3 Tagen zu spät")
        if (look == "gross") return // dann scrollt die Vorschau mit und das Blatt darf über sie
        val preview = page.onNodeWithText("8 Tage zu spät").getBoundsInRoot().bottom
        val sheet = page.onNodeWithContentDescription("Schließen").getBoundsInRoot().top
        assertTrue("Das Blatt verdeckt die Vorschau: $sheet über $preview", sheet > preview)
    }
}
