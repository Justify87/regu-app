package io.github.justify87.regu.feature.tasks

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.justify87.regu.core.designsystem.ReguTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

/** Zeichnet Seiten nach `build/bilder`, zum Ansehen: hell, dunkel und mit großer Schrift. Verglichen wird nichts, nur leere Bilder fallen durch. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "de-w480dp-h1056dp-xhdpi")
abstract class PicturesTest(protected val look: String) {
    init {
        if (look == "dunkel") RuntimeEnvironment.setQualifiers("+night")
        if (look == "gross") RuntimeEnvironment.setFontScale(2f)
    }

    @get:Rule val page = createComposeRule()

    /** [scrollTo] und [open] sind Texte auf der Seite, [open] wird angetippt und öffnet ein Blatt. [before] bedient die Seite vor dem Bild. */
    protected fun show(
        name: String,
        open: String? = null,
        scrollTo: String? = null,
        before: ComposeContentTestRule.() -> Unit = {},
        content: @Composable () -> Unit,
    ) {
        page.setContent { ReguTheme(content = content) }
        page.before()
        if (scrollTo != null) page.onAllNodes(hasText(scrollTo)).onFirst().performScrollTo()
        if (open != null) page.onAllNodes(hasText(open)).onFirst().performScrollTo().performClick()
        page.waitForIdle()
        val picture = page.onAllNodes(isRoot()).onFirst().captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, true)
        // Ein offenes Blatt ist ein eigenes Fenster, `captureToImage` übersieht es.
        if (open != null) {
            val sheet = Bitmap.createBitmap(picture.width, picture.height, Bitmap.Config.ARGB_8888)
            PixelCopy.request(ShadowDialog.getLatestDialog().window!!, sheet, { assertEquals(PixelCopy.SUCCESS, it) }, Handler(Looper.getMainLooper()))
            shadowOf(Looper.getMainLooper()).idle()
            Canvas(picture).drawBitmap(sheet, 0f, 0f, null)
        }
        val colors = (0 until picture.height step 7).flatMapTo(HashSet()) { y -> (0 until picture.width step 7).map { picture.getPixel(it, y) } }
        assertTrue("Bild ist leer: $name-$look", colors.size > 5)
        File("build/bilder").apply { mkdirs() }.resolve("$name-$look.png").outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    companion object {
        @JvmStatic
        @Parameters(name = "{0}")
        fun looks() = listOf("hell", "dunkel", "gross")
    }
}
