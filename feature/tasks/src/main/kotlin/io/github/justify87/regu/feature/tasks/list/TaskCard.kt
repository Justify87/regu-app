package io.github.justify87.regu.feature.tasks.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.urgencyColors
import io.github.justify87.regu.core.domain.Interval
import io.github.justify87.regu.core.domain.IntervalUnit
import io.github.justify87.regu.core.domain.RankedTask
import io.github.justify87.regu.core.domain.Urgency
import io.github.justify87.regu.feature.tasks.R
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun TaskCard(item: RankedTask, onDone: () -> Unit, onShowHistory: () -> Unit) {
    val colors = urgencyColors(item.urgency.heat)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.container, contentColor = colors.content),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        onClickLabel = stringResource(R.string.tasks_history_open),
                        onClick = onShowHistory,
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(text = item.task.title, style = MaterialTheme.typography.titleMedium)
                Text(text = dueText(item.urgency))
                Text(text = intervalText(item.task.intervalDays), style = MaterialTheme.typography.bodySmall)
            }
            TextButton(
                onClick = onDone,
                enabled = item.urgency.elapsedDays > 0,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.content),
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Text(stringResource(R.string.tasks_done))
            }
        }
    }
}

@Composable
internal fun HistoryDialog(history: TaskHistory, onClose: () -> Unit) {
    val format = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.tasks_history_title, history.title)) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(history.days) { Text(it.format(format)) }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(stringResource(R.string.tasks_history_close)) }
        },
    )
}

@Composable
private fun dueText(urgency: Urgency): String {
    val overdue = urgency.overdueDays.toInt()
    return when {
        overdue < 0 -> pluralStringResource(R.plurals.tasks_due_in, -overdue, -overdue)
        overdue == 0 -> stringResource(R.string.tasks_due_today)
        else -> pluralStringResource(R.plurals.tasks_overdue, overdue, overdue)
    }
}

@Composable
private fun intervalText(days: Int): String {
    val interval = Interval.ofDays(days)
    val text = when (interval.unit) {
        IntervalUnit.DAYS -> R.plurals.tasks_every_days
        IntervalUnit.WEEKS -> R.plurals.tasks_every_weeks
        IntervalUnit.MONTHS -> R.plurals.tasks_every_months
    }
    return pluralStringResource(text, interval.count, interval.count)
}
