package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color

/** Karte und Kreis einer Aufgabe. Mit [ring] steht die Farbe nur im Kreis, auch solange er offen ist. */
data class TaskLook(val container: Color, val content: Color, val ring: Signal? = null)

/** Ohne [signal] bleibt alles neutral. Änderungen blenden weich über. */
@Composable
fun taskLook(signal: Signal?, inRing: Boolean): TaskLook {
    val scheme = MaterialTheme.colorScheme
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val card = signal.takeIf { !inRing }
    val container by animateColorAsState(card?.color ?: scheme.surface, spec, label = "Fläche")
    val content by animateColorAsState(card?.ink ?: scheme.onSurface, spec, label = "Schrift")
    return TaskLook(container, content, signal.takeIf { inRing })
}
