package io.github.justify87.regu.core.designsystem

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DrawingsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    private fun motifs(style: DrawingStyle) =
        File("src/main/assets/motifs/${style.file}.txt").readLines().map { it.substringBefore('\t') }

    @Test
    fun `jede Zeichnung laesst sich lesen und liegt in ihrem Rahmen`() {
        for (style in DrawingStyle.entries) for (motif in motifs(style)) {
            val drawing = Drawings.of(context, motif, style)
            assertNotNull("$motif $style", drawing)
            val side = if (style == DrawingStyle.DUOTONE) 256f else 24f
            drawing!!.parts.forEach {
                val bounds = it.path.getBounds()
                assertTrue("$motif $style $bounds", bounds.width + bounds.height > 0 && bounds.left > -side / 8 && bounds.right < side * 9 / 8)
                assertTrue("$motif $style $bounds", bounds.top > -side / 8 && bounds.bottom < side * 9 / 8)
            }
        }
    }

    @Test
    fun `zu jeder bunten Zeichnung gibt es eine einfarbige`() =
        assertEquals(motifs(DrawingStyle.COLORFUL), motifs(DrawingStyle.COLORFUL_PLAIN))
}
