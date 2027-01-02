package io.github.justify87.regu.feature.tasks

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.PaperShape
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.core.designsystem.R as DesignR

/** So viel Platz bleibt am Ende frei, damit der Hauptknopf nichts verdeckt. */
private val ButtonRoom = 112.dp

/** Eine Seite, die als Ganzes scrollt. [dimmed] dunkelt nur das Papier ab, der Kopf bleibt klar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PaperPage(
    name: String,
    bar: @Composable RowScope.() -> Unit,
    title: @Composable ColumnScope.() -> Unit,
    scroll: ScrollState,
    button: (@Composable () -> Unit)? = null,
    snackbar: (@Composable () -> Unit)? = null,
    dimmed: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) = PaperFrame(name, bar, title, button = button, snackbar = snackbar) {
    Column(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            // Über der Tastatur endet die Fläche, damit das Feld, in das getippt wird, sichtbar bleibt.
            .windowInsetsPadding(WindowInsets.ime)
            .verticalScroll(scroll)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .padding(top = 12.dp, bottom = if (button == null) 24.dp else ButtonRoom),
        content = content,
    )
    val dim by animateFloatAsState(if (dimmed) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "Abdunkeln")
    val scrim = BottomSheetDefaults.ScrimColor
    Spacer(Modifier.fillMaxSize().drawBehind { if (dim > 0f) drawRect(scrim, alpha = dim.coerceAtMost(1f)) })
}

/**
 * Blauer Kopf mit großer Überschrift, darunter Papier, unten rechts höchstens ein Hauptknopf, auch über der Tastatur.
 * [name] hört nur die Vorlesehilfe. [below] steht noch im Kopf und geht bis an den Rand. [paper] scrollt selbst.
 */
@Composable
internal fun PaperFrame(
    name: String,
    bar: @Composable RowScope.() -> Unit,
    title: @Composable ColumnScope.() -> Unit,
    below: (@Composable () -> Unit)? = null,
    button: (@Composable () -> Unit)? = null,
    snackbar: (@Composable () -> Unit)? = null,
    paper: @Composable () -> Unit,
) {
    // Surface gibt auch die Textfarbe vor, sonst wäre Text im Dunkeln schwarz auf schwarz.
    Surface(
        modifier = Modifier.fillMaxSize().semantics { paneTitle = name },
        color = RegisterColors.backdrop,
        contentColor = RegisterColors.onBackdrop,
    ) {
        Box {
            Column {
                Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        content = bar,
                    )
                    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = if (below == null) 20.dp else 12.dp), content = title)
                    below?.invoke()
                }
                Surface(Modifier.fillMaxWidth().weight(1f), shape = PaperShape, color = RegisterColors.page, content = paper)
            }
            if (button != null) {
                Box(Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp)) { button() }
            }
            if (snackbar != null) {
                Box(Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing)) { snackbar() }
            }
        }
    }
}

@Composable
internal fun BarIcon(@DrawableRes icon: Int, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) { Icon(painterResource(icon), description) }
}

@Composable
internal fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 64.dp),
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Icon(painterResource(DesignR.drawable.ic_check), null)
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 10.dp))
    }
}

/** Das Symbol vor einer Angabe. Grau heißt, hier ist noch nichts eingestellt. */
@Composable
internal fun IconCircle(@DrawableRes icon: Int, filled: Boolean = true) =
    IconCircle(filled) { Icon(painterResource(icon), contentDescription = null, tint = it) }

/** [content] bekommt die passende Farbe. */
@Composable
internal fun IconCircle(filled: Boolean = true, content: @Composable (tint: Color) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (filled) scheme.primaryContainer else scheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        content(if (filled) scheme.onPrimaryContainer else scheme.onSurfaceVariant)
    }
}

/** Die Überschrift einer Seite, die nichts zum Eintippen hat. */
@Composable
internal fun PageTitle(text: String) =
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })

/** Seiten eines Bildschirms, die nacheinander aufgehen. Die größere gleitet von rechts herein. */
@Composable
internal fun <T : Comparable<T>> PageSwitch(page: T, content: @Composable (T) -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val side = if (targetState > initialState) 1 else -1
            fadeIn(motion.defaultEffectsSpec()) + slideInHorizontally(motion.defaultSpatialSpec<IntOffset>()) { side * it / 4 } togetherWith
                fadeOut(motion.defaultEffectsSpec()) + slideOutHorizontally(motion.defaultSpatialSpec<IntOffset>()) { -side * it / 4 }
        },
        label = "Seite",
    ) { content(it) }
}
