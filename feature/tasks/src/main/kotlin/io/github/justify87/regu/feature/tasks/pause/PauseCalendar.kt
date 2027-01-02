package io.github.justify87.regu.feature.tasks.pause

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.label
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import io.github.justify87.regu.core.designsystem.R as DesignR

private const val WEEK = 7

/** Ein Monat zum Blättern, die Pause liegt als Band darin. Vergangene Tage lassen sich nicht wählen. */
@Composable
internal fun PauseCalendar(pause: Pause, today: LocalDate, onPick: (LocalDate) -> Unit) {
    var ahead by rememberSaveable { mutableLongStateOf(ChronoUnit.MONTHS.between(YearMonth.from(today), YearMonth.from(maxOf(pause.from, today)))) }
    val month = YearMonth.from(today).plusMonths(ahead)
    val locale = LocalLocale.current.platformLocale
    // Ohne Land, etwa nur "Deutsch", begänne die Woche sonst am Sonntag.
    val firstWeekday = (if (locale.country.isEmpty()) WeekFields.ISO else WeekFields.of(locale)).firstDayOfWeek
    val first = month.atDay(1)
    val before = (first.dayOfWeek.value - firstWeekday.value + WEEK) % WEEK
    Column(Modifier.padding(horizontal = 4.dp, vertical = 8.dp)) {
        Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(month.label("MMMMyyyy"), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { ahead-- }, enabled = ahead > 0) {
                Icon(painterResource(DesignR.drawable.ic_next), stringResource(R.string.tasks_pause_month_before), Modifier.rotate(180f))
            }
            IconButton(onClick = { ahead++ }) { Icon(painterResource(DesignR.drawable.ic_next), stringResource(R.string.tasks_pause_month_after)) }
        }
        // Jeder Tag nennt der Vorlesehilfe seinen Wochentag selbst.
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
            repeat(WEEK) {
                Text(
                    text = firstWeekday.plus(it.toLong()).label(TextStyle.SHORT),
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
        (0 until before + month.lengthOfMonth()).chunked(WEEK).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(WEEK) { column ->
                    val day = week.getOrNull(column)?.minus(before)?.takeIf { it >= 0 }?.let { first.plusDays(it.toLong()) }
                    if (day == null) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        Day(day, pause, today, rowStart = column == 0, rowEnd = column == WEEK - 1, { onPick(day) }, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun Day(day: LocalDate, pause: Pause, today: LocalDate, rowStart: Boolean, rowEnd: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val inside = day in pause
    val edge = day == pause.from || day == pause.last
    val name = day.label("EEEEdMMMMyyyy")
    val past = day < today
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .selectable(inside, enabled = !past, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        if (inside) {
            val start = if (day == pause.from || rowStart) 20.dp else 0.dp
            val end = if (day == pause.last || rowEnd) 20.dp else 0.dp
            Spacer(
                Modifier.matchParentSize().padding(vertical = 4.dp).alpha(if (past) 0.5f else 1f)
                    .clip(RoundedCornerShape(start, end, end, start)).background(scheme.primaryContainer),
            )
        }
        if (edge) Spacer(Modifier.matchParentSize().padding(vertical = 4.dp).clip(RoundedCornerShape(20.dp)).background(scheme.primary))
        Text(
            text = day.dayOfMonth.toString(),
            modifier = Modifier.alpha(if (past && !edge) 0.5f else 1f).clearAndSetSemantics {},
            style = if (edge || day == today) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = when {
                edge -> scheme.onPrimary
                inside -> scheme.onPrimaryContainer
                day == today -> scheme.primary
                else -> scheme.onSurface
            },
        )
    }
}
