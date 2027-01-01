package io.github.justify87.regu.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

/** Ohne [tint] kommen die Grundfarben vom Handy (Material You). Bewegungen sind federnd. */
@Composable
fun ReguTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    tint: Tint? = null,
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = reguColors(tint, darkTheme),
        motionScheme = MotionScheme.expressive(),
        typography = ReguTypography,
        content = content,
    )
}

/** So sähen die Knöpfe mit [tint] aus. Zum Zeigen in der Auswahl. */
@Composable
fun tintSample(tint: Tint?): Color = reguColors(tint, MaterialTheme.colorScheme.surface.luminance() < 0.5f).primary

@Composable
private fun reguColors(tint: Tint?, dark: Boolean): ColorScheme {
    if (tint != null) return remember(tint, dark) { tint.scheme(dark) }
    val context = LocalContext.current
    return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}
