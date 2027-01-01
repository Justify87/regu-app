package io.github.justify87.regu.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Ein Regler, dessen Bahn zeigt, was an jeder Stelle herauskommt. [colorAt] liefert die Farbe zu einem Wert. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    colorAt: (Float) -> Color,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    /** Ändert sich das, wird die Bahn neu gezeichnet. */
    key: Any? = null,
) {
    val track = remember(key) { Brush.horizontalGradient(List(13) { colorAt(range.start + (range.endInclusive - range.start) * it / 12).shown() }) }
    val state = remember(range) { SliderState(value, trackRange = range) }
    state.value = value
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.clearAndSetSemantics {})
        Slider(
            state = state,
            onValueChange = onChange,
            modifier = Modifier.semantics { contentDescription = label },
            thumb = { Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White).border(3.dp, Color(0xFF2B2D33), CircleShape)) },
            track = { Box(Modifier.fillMaxWidth().height(16.dp).clip(CircleShape).background(track)) },
        )
    }
}
