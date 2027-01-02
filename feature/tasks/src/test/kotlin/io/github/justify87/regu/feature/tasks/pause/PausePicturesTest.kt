package io.github.justify87.regu.feature.tasks.pause

import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.feature.tasks.PicturesTest
import java.time.LocalDate
import org.junit.Test

class PausePicturesTest(look: String) : PicturesTest(look) {
    private val today = LocalDate.of(2027, 1, 6)

    private fun show(name: String, pause: Pause?) = show(name) { PauseScreen(PauseUiState.Ready(today, pause), {}, {}) }

    @Test
    fun neu() = show("pause-neu", null)

    @Test
    fun laeuft() = show("pause-laeuft", Pause(today.minusDays(3), today.plusDays(12)))

    @Test
    fun geplant() = show("pause-geplant", Pause(today.plusDays(5), today.plusDays(15)))
}
