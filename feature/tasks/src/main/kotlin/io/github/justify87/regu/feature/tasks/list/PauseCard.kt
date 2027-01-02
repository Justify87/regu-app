package io.github.justify87.regu.feature.tasks.list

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
import java.time.LocalDate

/** Erklärt, warum gerade nichts Farbe hat. In der Farbe des Kopfes, denn die der Aufgaben heißt dringend. */
@Composable
internal fun PauseCard(until: LocalDate, today: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
        Row(
            modifier = Modifier
                .clickable(onClickLabel = stringResource(R.string.tasks_settings), role = Role.Button, onClick = onClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painterResource(DesignR.drawable.ic_pause), null)
            Text(stringResource(R.string.tasks_pause_card, until.label("EEEEdMMMM", today)), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
