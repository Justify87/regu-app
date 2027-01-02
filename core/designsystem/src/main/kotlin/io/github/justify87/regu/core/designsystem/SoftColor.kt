package io.github.justify87.regu.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

/** Sanfte Farben für Kategorien. Gelb, Orange und Rot fehlen: Die gehören den Aufgaben. */
enum class SoftColor(private val light: Color, private val dark: Color, private val lightInk: Color, private val darkInk: Color) {
    BLUE(Color(0xFFD3E4FB), Color(0xFF274872), Color(0xFF1F4A80), Color(0xFFCFE2FF)),
    TURQUOISE(Color(0xFFC8E8EB), Color(0xFF1C4B50), Color(0xFF0F474D), Color(0xFFC8E8EB)),
    GREEN(Color(0xFFCFE9D3), Color(0xFF2A4A33), Color(0xFF1F4A2C), Color(0xFFCFE9D3)),
    VIOLET(Color(0xFFE6DCFF), Color(0xFF453A6E), Color(0xFF46367A), Color(0xFFE6DCFF)),
    PINK(Color(0xFFFBD9E5), Color(0xFF63324A), Color(0xFF782C4E), Color(0xFFFBD9E5)),
    GREY(Color(0xFFE1E2E8), Color(0xFF3B3D44), Color(0xFF35373E), Color(0xFFE1E2E8)),
    ;

    val disc: Color @Composable @ReadOnlyComposable get() = if (darkPage()) dark else light
    val ink: Color @Composable @ReadOnlyComposable get() = if (darkPage()) darkInk else lightInk

    /** Blasser, damit sich eine bunte Zeichnung davon abhebt. */
    val paleDisc: Color @Composable @ReadOnlyComposable get() = disc.copy(alpha = 0.6f).compositeOver(MaterialTheme.colorScheme.surface)
}

@Composable
@ReadOnlyComposable
internal fun darkPage() = MaterialTheme.colorScheme.surface.luminance() < 0.5f
