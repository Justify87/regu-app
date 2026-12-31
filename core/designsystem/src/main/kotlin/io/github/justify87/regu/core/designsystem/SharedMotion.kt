package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.ResizeMode.Companion.scaleToBounds
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.navigation3.ui.LocalNavAnimatedContentScope

private val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

// Der alte Inhalt ist weg, bevor der neue erscheint. Sonst liegen beide Texte lesbar übereinander.
private const val FADE_OUT = 90
private const val FADE_IN = 210

/** Umschließt die Navigation, damit [SharedCard] über Bildschirme hinweg wirkt. */
@Composable
fun SharedMotion(content: @Composable () -> Unit) {
    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this, content = content)
    }
}

/**
 * Farbige Karte. Hat ein anderer Bildschirm eine mit demselben [key], wächst beim Wechsel eine
 * in die andere: Die Fläche bleibt dabei deckend, nur der Inhalt blendet über.
 */
@Composable
fun SharedCard(
    key: String,
    shape: Shape,
    colors: UrgencyColors,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var surface: Modifier = Modifier
    var inner: Modifier = Modifier
    LocalSharedTransitionScope.current?.run {
        val visibility = LocalNavAnimatedContentScope.current
        val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
        val bounds = BoundsTransform { _, _ -> spring }
        surface = Modifier.sharedElement(rememberSharedContentState("$key Fläche"), visibility, bounds)
        inner = Modifier.sharedBounds(
            sharedContentState = rememberSharedContentState("$key Inhalt"),
            animatedVisibilityScope = visibility,
            enter = fadeIn(tween(FADE_IN, delayMillis = FADE_OUT)),
            exit = fadeOut(tween(FADE_OUT)),
            boundsTransform = bounds,
            resizeMode = scaleToBounds(ContentScale.FillWidth, Alignment.TopCenter),
            zIndexInOverlay = 1f,
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
    Box(modifier.fillMaxWidth()) {
        Box(Modifier.matchParentSize().then(surface).background(colors.container, shape))
        Box(inner.fillMaxWidth().clip(shape)) {
            CompositionLocalProvider(LocalContentColor provides colors.content, content = content)
        }
    }
}
