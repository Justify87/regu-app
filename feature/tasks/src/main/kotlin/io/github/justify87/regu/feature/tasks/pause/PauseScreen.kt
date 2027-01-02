package io.github.justify87.regu.feature.tasks.pause

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.core.designsystem.OptionChip
import io.github.justify87.regu.core.designsystem.OptionLook
import io.github.justify87.regu.core.designsystem.Segments
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.MainButton
import io.github.justify87.regu.feature.tasks.PageTitle
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.label
import io.github.justify87.regu.feature.tasks.nextDateText
import io.github.justify87.regu.feature.tasks.settings.Group
import io.github.justify87.regu.feature.tasks.settings.Line
import io.github.justify87.regu.feature.tasks.settings.SettingLine
import java.time.LocalDate
import io.github.justify87.regu.core.designsystem.R as DesignR

private val PauseSaver = listSaver<Pause, Long>(
    save = { listOf(it.from.toEpochDay(), it.until.toEpochDay()) },
    restore = { (from, until) -> Pause(LocalDate.ofEpochDay(from), LocalDate.ofEpochDay(until)) },
)

@Composable
internal fun PauseRoute(onBack: () -> Unit, viewModel: PauseViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PauseScreen(state, viewModel::onAction, onBack)
}

/** Im Kopf steht immer das Ergebnis. Eine neue Pause gilt erst mit dem Hauptknopf, Änderungen an einer bestehenden sofort. */
@Composable
internal fun PauseScreen(state: PauseUiState, onAction: (PauseAction) -> Unit, onBack: () -> Unit) {
    val title = stringResource(R.string.tasks_pause)
    val ready = state as? PauseUiState.Ready
    val today = ready?.today ?: LocalDate.MIN
    val stored = ready?.pause
    var shown by rememberSaveable(stored, today, stateSaver = PauseSaver) { mutableStateOf(stored ?: newPause(today)) }
    var left by rememberSaveable { mutableStateOf(false) }
    val leaveWith = { pause: Pause? ->
        if (!left) {
            left = true
            onAction(PauseAction.Set(pause))
            onBack()
        }
    }
    PaperPage(
        name = title,
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onBack) },
        title = {
            PageTitle(title)
            if (ready != null) Result(shown, today)
        },
        scroll = rememberScrollState(),
        button = if (ready == null || stored != null) null else {
            {
                val text = if (shown.from <= today) R.string.tasks_pause_start else R.string.tasks_pause_plan
                MainButton(stringResource(text), onClick = { leaveWith(shown) })
            }
        },
    ) {
        if (ready == null) return@PaperPage
        Choices(shown, stored, today) { new ->
            shown = new
            if (stored != null) onAction(PauseAction.Set(new))
        }
        if (stored != null) {
            Group {
                val text = if (stored.from <= today) R.string.tasks_pause_end else R.string.tasks_pause_cancel
                SettingLine(DesignR.drawable.ic_close, stringResource(text)) { leaveWith(null) }
            }
        }
        Afterwards()
    }
}

@Composable
private fun Result(pause: Pause, today: LocalDate) {
    val running = pause.from < today
    val days = (if (running) pause.copy(from = today) else pause).days.toInt()
    Column(Modifier.padding(top = 8.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        Text(
            text = pluralStringResource(if (running) R.plurals.tasks_pause_days_left else R.plurals.tasks_pause_days, days, days),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(stringResource(R.string.tasks_pause_back, pause.until.label("EEEEdMMMM", today)), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Choices(pause: Pause, stored: Pause?, today: LocalDate, onChange: (Pause) -> Unit) {
    // Was schon läuft, hat seinen Beginn hinter sich.
    val running = stored != null && stored.from < today
    var edge by rememberSaveable { mutableStateOf(Edge.FIRST) }
    val picked = if (running) Edge.LAST else edge
    Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!running) {
            Segments {
                val from = stringResource(R.string.tasks_from, nextDateText(pause.from, today))
                val last = stringResource(R.string.tasks_pause_last, nextDateText(pause.last, today))
                OptionChip(from, picked == Edge.FIRST, { edge = Edge.FIRST }, look = OptionLook.TONAL)
                OptionChip(last, picked == Edge.LAST, { edge = Edge.LAST }, look = OptionLook.TONAL)
            }
        }
        Segments {
            (1L..3L).map { it to pause.lasting(it) }.filter { (_, it) -> it.until > today }.forEach { (weeks, lasting) ->
                OptionChip(pluralStringResource(R.plurals.tasks_pause_weeks, weeks.toInt(), weeks.toInt()), pause == lasting, { onChange(lasting) })
            }
        }
    }
    Group {
        PauseCalendar(pause, today) { day ->
            onChange(pause.with(picked, day))
            edge = Edge.LAST
        }
    }
}

@Composable
private fun Afterwards() = Group(stringResource(R.string.tasks_pause_after)) {
    Line(DesignR.drawable.ic_repeat, stringResource(R.string.tasks_pause_often), stringResource(R.string.tasks_pause_often_explain))
    Line(DesignR.drawable.ic_flag, stringResource(R.string.tasks_pause_rare), stringResource(R.string.tasks_pause_rare_explain))
}
