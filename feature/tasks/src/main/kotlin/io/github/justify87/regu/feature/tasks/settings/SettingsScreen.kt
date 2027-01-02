package io.github.justify87.regu.feature.tasks.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.core.designsystem.tintSample
import io.github.justify87.regu.core.domain.AppColor
import io.github.justify87.regu.core.domain.Brightness
import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.core.domain.openPause
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.ChoiceSheet
import io.github.justify87.regu.feature.tasks.PageTitle
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.RoundButton
import io.github.justify87.regu.feature.tasks.colors.Strip
import io.github.justify87.regu.feature.tasks.colors.label
import io.github.justify87.regu.feature.tasks.colors.rememberTaskPaint
import io.github.justify87.regu.feature.tasks.icons.label
import io.github.justify87.regu.core.designsystem.R as DesignR

internal class SettingsLinks(
    val onPause: () -> Unit,
    val onColors: () -> Unit,
    val onIcons: () -> Unit,
    val onCategories: () -> Unit,
    val onAbout: () -> Unit,
    val onBack: () -> Unit,
)

private enum class Open { DAY_START, BRIGHTNESS, COLOR, AUTO_BACKUP, TODAY, REFILL }

@Composable
internal fun SettingsRoute(links: SettingsLinks, atTestMode: Boolean, viewModel: SettingsViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(state, viewModel::onAction, links, atTestMode)
}

/** Alles gilt sofort. Der Stand steht unter dem Namen, damit man zum Nachsehen nichts öffnen muss. */
@Composable
internal fun SettingsScreen(state: SettingsUiState, onAction: (SettingsAction) -> Unit, links: SettingsLinks, atTestMode: Boolean = false) {
    val host = remember { SnackbarHostState() }
    val title = stringResource(R.string.tasks_settings)
    val scroll = rememberScrollState()
    PaperPage(
        name = title,
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), links.onBack) },
        title = { PageTitle(title) },
        scroll = scroll,
        snackbar = { SnackbarHost(host) },
    ) {
        if (state is SettingsUiState.Ready) {
            if (atTestMode) ScrollToEndOnce(scroll)
            Groups(state, onAction, links)
            BackupNoticeEffect(state.notice, host, onShown = { onAction(SettingsAction.NoticeShown) })
            if (state.pendingImport != null) ImportDialog(state.pendingImport, state.taskCount, onAction)
        }
    }
}

@Composable
private fun Groups(state: SettingsUiState.Ready, onAction: (SettingsAction) -> Unit, links: SettingsLinks) {
    var open by rememberSaveable { mutableStateOf<Open?>(null) }
    val settings = state.settings
    val change: ((UserSettings) -> UserSettings) -> Unit = { onAction(SettingsAction.Change(it)) }
    val pause = settings.openPause(state.today)
    Group { SettingLine(DesignR.drawable.ic_pause, stringResource(R.string.tasks_pause), pause.text(state.today), onClick = links.onPause) }
    Group(stringResource(R.string.tasks_settings_list)) {
        DaysAhead(settings.daysAhead) { by -> change { it.copy(daysAhead = it.daysAhead + by) } }
        SettingLine(DesignR.drawable.ic_clock, stringResource(R.string.tasks_day_start), dayStartText(settings.dayStartsAt)) { open = Open.DAY_START }
        TaskColorsLine(settings.taskColors, links.onColors)
        SwitchLine(DesignR.drawable.ic_done, stringResource(R.string.tasks_settings_done), settings.showDone) { on ->
            change { it.copy(showDone = on) }
        }
    }
    Group(stringResource(R.string.tasks_settings_look)) {
        SettingLine(DesignR.drawable.ic_brightness, stringResource(R.string.tasks_settings_brightness), stringResource(settings.brightness.label)) {
            open = Open.BRIGHTNESS
        }
        SettingLine(DesignR.drawable.ic_palette, stringResource(R.string.tasks_settings_color), stringResource(settings.color.label)) {
            open = Open.COLOR
        }
        SettingLine(DesignR.drawable.ic_shapes, stringResource(R.string.tasks_icon_style), stringResource(settings.iconStyle.label), onClick = links.onIcons)
    }
    Group(stringResource(R.string.tasks_title)) {
        SwitchLine(
            icon = DesignR.drawable.ic_text,
            name = stringResource(R.string.tasks_settings_names),
            on = settings.readNames,
            explain = stringResource(R.string.tasks_settings_names_explain),
        ) { on -> change { it.copy(readNames = on) } }
        val none = stringResource(R.string.tasks_categories_none)
        SettingLine(DesignR.drawable.ic_label, stringResource(R.string.tasks_categories), state.categories.joinToString().ifEmpty { none }) {
            links.onCategories()
        }
    }
    Group(stringResource(R.string.tasks_settings_backup_title)) {
        val auto = if (state.testMode.on) stringResource(R.string.tasks_auto_backup_resting) else state.auto.text(state.today)
        SettingLine(DesignR.drawable.ic_folder, stringResource(R.string.tasks_auto_backup), auto, enabled = !state.testMode.on) { open = Open.AUTO_BACKUP }
        val backup = rememberBackupFiles(if (state.testMode.on) "regu-test-${state.today}" else "regu-${state.today}", onAction)
        SettingLine(DesignR.drawable.ic_save, stringResource(R.string.tasks_backup_create), enabled = state.taskCount > 0, onClick = backup.create)
        SettingLine(DesignR.drawable.ic_restore, stringResource(R.string.tasks_backup_restore), onClick = backup.restore)
    }
    Group {
        SwitchLine(DesignR.drawable.ic_test, stringResource(R.string.tasks_test_mode), state.testMode.on, stringResource(R.string.tasks_test_mode_explain)) {
            onAction(SettingsAction.UseTestMode(it))
        }
        if (state.testMode.on) {
            SettingLine(DesignR.drawable.ic_calendar, stringResource(R.string.tasks_test_today), todayText(state.today, state.testMode.daysAhead)) { open = Open.TODAY }
            SettingLine(DesignR.drawable.ic_repeat, stringResource(R.string.tasks_test_refill), countText(state.taskCount)) { open = Open.REFILL }
        }
    }
    Group { SettingLine(DesignR.drawable.ic_info, stringResource(R.string.tasks_about), onClick = links.onAbout) }
    when (open) {
        Open.DAY_START -> DayStartSheet(settings.dayStartsAt, { new -> change { it.copy(dayStartsAt = new) } }, onClosed = { open = null })
        Open.BRIGHTNESS -> BrightnessSheet(settings.brightness, { new -> change { it.copy(brightness = new) } }, onClosed = { open = null })
        Open.COLOR -> ColorSheet(settings.color, { new -> change { it.copy(color = new) } }, onClosed = { open = null })
        Open.AUTO_BACKUP -> AutoBackupSheet(state.auto, onAction, onClosed = { open = null })
        Open.TODAY -> TodaySheet(state.today, state.testMode.daysAhead, onAction, onClosed = { open = null })
        Open.REFILL -> RefillSheet(onAction, onClosed = { open = null })
        null -> Unit
    }
}

@Composable
private fun TaskColorsLine(colors: TaskColors, onClick: () -> Unit) {
    val off = colors.place == ColorPlace.OFF
    SettingLine(
        icon = DesignR.drawable.ic_drop,
        name = stringResource(R.string.tasks_colors),
        now = stringResource(if (off) R.string.tasks_colors_off else colors.palette.label),
        end = { if (!off) Strip(rememberTaskPaint(colors), Modifier.width(88.dp)) },
        onClick = onClick,
    )
}

@Composable
private fun DaysAhead(days: Int, onChange: (Int) -> Unit) = Line(DesignR.drawable.ic_calendar, stringResource(R.string.tasks_settings_days), null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RoundButton(
            icon = DesignR.drawable.ic_remove,
            description = stringResource(R.string.tasks_settings_days_less),
            onClick = { onChange(-1) },
            enabled = days > UserSettings.DAYS_AHEAD.first,
        )
        Text(
            text = days.toString(),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 40.dp),
        )
        RoundButton(
            icon = DesignR.drawable.ic_add,
            description = stringResource(R.string.tasks_settings_days_more),
            onClick = { onChange(1) },
            enabled = days < UserSettings.DAYS_AHEAD.last,
        )
    }
}

@Composable
private fun BrightnessSheet(now: Brightness, onPick: (Brightness) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_settings_brightness), onClosed) { close ->
        Brightness.entries.forEach {
            ChoiceRow(stringResource(it.label), selected = it == now, onClick = {
                onPick(it)
                close()
            })
        }
    }

@Composable
private fun ColorSheet(now: AppColor, onPick: (AppColor) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_settings_color), onClosed) { close ->
        Text(
            text = stringResource(R.string.tasks_settings_color_explain),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        )
        AppColor.entries.forEach {
            ChoiceRow(stringResource(it.label), selected = it == now, dot = tintSample(it.tint), onClick = {
                onPick(it)
                close()
            })
        }
    }

/** Der Testmodus steht fast ganz unten. Nach dem Zurückkommen von einer anderen Seite bleibt die Stelle, wie sie war. */
@Composable
private fun ScrollToEndOnce(scroll: ScrollState) {
    var done by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (done) return@LaunchedEffect
        done = true
        scroll.scrollTo(scroll.maxValue)
    }
}
