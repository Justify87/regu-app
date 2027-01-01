package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph

/** Einmal für alle Karten: Das Berechnen ist teuer und bremste sonst jede Karte beim Scrollen. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val RingToCookie by lazy { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }

/** Ein offener Ring, der sich beim Erledigen federnd in eine gefüllte Form mit Haken verwandelt. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DoneMark(done: Boolean, look: TaskLook, modifier: Modifier = Modifier) {
    // Schwingt über 1 hinaus: Das gibt der Größe den Schwung, die Form selbst bleibt zwischen 0 und 1.
    val progress by animateFloatAsState(
        targetValue = if (done) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "Erledigt",
    )
    val path = remember { Path() }
    Box(
        modifier = modifier.size(22.dp).graphicsLayer {
            scaleX = 1f + 0.2f * progress
            scaleY = scaleX
        },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            RingToCookie.toPath(progress.coerceIn(0f, 1f), path)
            path.transform(Matrix().apply { scale(size.width, size.height) })
            if (look.ring != null) drawPath(path, look.ring.color) else drawPath(path, look.content, alpha = progress.coerceIn(0f, 1f))
            drawPath(path, look.content, style = Stroke(2.dp.toPx()))
        }
        Icon(
            painter = painterResource(R.drawable.ic_check),
            contentDescription = null,
            tint = look.ring?.ink ?: look.container,
            modifier = Modifier.size(15.dp).graphicsLayer {
                scaleX = progress.coerceAtLeast(0f)
                scaleY = scaleX
                alpha = progress.coerceIn(0f, 1f)
            },
        )
    }
}
