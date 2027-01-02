package io.github.justify87.regu.feature.tasks.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.badgeColor
import io.github.justify87.regu.core.designsystem.taskLook
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Mark
import io.github.justify87.regu.core.domain.PlannedTask
import io.github.justify87.regu.feature.tasks.DoneButton
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.colors.TaskPaint
import io.github.justify87.regu.feature.tasks.icons.TaskIcon

/** Der Name, auf Wunsch mit Icon. Wie dringend es ist, sagen Farbe und Zähler. Ohne [iconStyle] trägt an diesem Tag keine Aufgabe ein Icon. */
@Composable
internal fun TaskCard(
    item: PlannedTask,
    paint: TaskPaint,
    iconStyle: IconStyle?,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val signal = remember(item, paint) { paint.of(item) }
    val look = taskLook(signal, paint.inRing)
    val missed = item.missed
    // Auf einer farbigen Karte gilt immer die dazu passende Schrift.
    val pale = (item.mark == Mark.DONE || item.mark == Mark.ENDED) && (signal == null || paint.inRing)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = look.container,
        contentColor = look.content,
    ) {
        Row(
            modifier = Modifier
                .clickable(onClickLabel = stringResource(R.string.tasks_open), onClick = onOpen)
                .heightIn(min = 52.dp)
                .padding(start = 4.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DoneButton(item.task.title, item.mark, look, onToggle)
            val ink = if (pale) MaterialTheme.colorScheme.onSurfaceVariant else look.content
            // Auch ohne Icon bleibt der Platz frei, damit alle Namen untereinander stehen.
            if (iconStyle != null) TaskIcon(item.task.icon, iconStyle, ink, modifier = Modifier.padding(end = 8.dp))
            Text(
                text = item.task.title,
                style = MaterialTheme.typography.bodyLarge,
                color = ink,
                modifier = Modifier.weight(1f).padding(vertical = 8.dp),
            )
            if (missed > 0) MissedCount(missed, badgeColor(look.container, look.content))
        }
    }
}

@Composable
private fun MissedCount(count: Int, color: Color) {
    val description = pluralStringResource(R.plurals.tasks_missed, count, count)
    Text(
        text = stringResource(R.string.tasks_missed_short, count),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .background(color, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .semantics { contentDescription = description },
    )
}
