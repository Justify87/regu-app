package io.github.justify87.regu.core.designsystem

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class UrgencyColorsTest {
    @Test
    fun `Text ist auf jeder Signalfarbe und jedem Zwischenton gut lesbar`() {
        for (dark in listOf(false, true)) for (step in 0..100) {
            val heat = 1f + step * 0.02f
            val contrast = (signalColor(heat, dark).luminance() + 0.05f) / (OnSignal.luminance() + 0.05f)
            assertTrue("dunkel=$dark, heat=$heat: nur $contrast zu 1", contrast >= 4.5f)
        }
    }
}
