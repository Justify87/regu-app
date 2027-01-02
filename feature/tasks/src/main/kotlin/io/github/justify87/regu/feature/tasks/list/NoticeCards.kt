package io.github.justify87.regu.feature.tasks.list

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.R as DesignR
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.label
import io.github.justify87.regu.feature.tasks.skippedText
import java.time.LocalDate

/** Erklärt, warum gerade nichts Farbe hat. */
@Composable
internal fun PauseCard(until: LocalDate, today: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier) = NoticeCard(
    icon = DesignR.drawable.ic_pause,
    text = stringResource(R.string.tasks_pause_card, until.label("EEEEdMMMM", today)),
    opens = stringResource(R.string.tasks_pause),
    onClick = onClick,
    modifier = modifier,
)

/** Erklärt, wo die eigenen Aufgaben sind, und welcher Tag gilt, wenn er vorgestellt ist. */
@Composable
internal fun TestModeCard(daysAhead: Long, today: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier) = NoticeCard(
    icon = DesignR.drawable.ic_test,
    text = if (daysAhead == 0L) stringResource(R.string.tasks_test_mode) else stringResource(R.string.tasks_test_mode_card, skippedText(today, daysAhead)),
    opens = stringResource(R.string.tasks_settings),
    onClick = onClick,
    modifier = modifier,
)

/** In der Farbe des Kopfes, denn die der Aufgaben heißt dringend. [opens] hört nur die Vorlesehilfe. */
@Composable
private fun NoticeCard(@DrawableRes icon: Int, text: String, opens: String, onClick: () -> Unit, modifier: Modifier) {
    Surface(modifier.fillMaxWidth(), MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
        Row(
            modifier = Modifier
                .clickable(onClickLabel = opens, role = Role.Button, onClick = onClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painterResource(icon), null)
            Text(text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
