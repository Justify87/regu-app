package io.github.justify87.regu.feature.tasks.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.SharedCard
import io.github.justify87.regu.core.designsystem.urgencyColors
import io.github.justify87.regu.core.domain.RankedTask
import io.github.justify87.regu.feature.tasks.DoneButton
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.dueText
import io.github.justify87.regu.feature.tasks.intervalText
import io.github.justify87.regu.feature.tasks.sharedKey

@Composable
internal fun TaskCard(
    item: RankedTask,
    shape: Shape,
    onDone: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = urgencyColors(item.urgency.heat)
    SharedCard(key = sharedKey(item.task.id), shape = shape, colors = colors, modifier = modifier) {
        Row(
            modifier = Modifier
                .clickable(onClickLabel = stringResource(R.string.tasks_open), onClick = onOpen)
                .heightIn(min = 84.dp)
                .padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DoneButton(item.task.title, done = item.urgency.elapsedDays == 0L, colors, onDone)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.task.title, style = MaterialTheme.typography.titleLarge)
                Text(dueText(item.urgency), style = MaterialTheme.typography.bodyLarge)
                Text(intervalText(item.task.intervalDays), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
