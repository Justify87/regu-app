package io.github.justify87.regu.feature.tasks.edit

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.core.designsystem.PaperShape
import io.github.justify87.regu.core.designsystem.RegisterColors
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.dayText
import io.github.justify87.regu.core.designsystem.R as DesignR
import java.time.LocalDate
import kotlinx.coroutines.launch

/** Was gerade als Blatt von unten offen ist, immer nur eines. */
internal enum class Sheet { NUMBER, START, CATEGORY }

/** [content] bekommt eine Funktion, die das Blatt nach unten gleiten lässt. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoiceSheet(title: String, onClosed: () -> Unit, content: @Composable ColumnScope.(close: () -> Unit) -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { state.hide() }.invokeOnCompletion { onClosed() } }
    ModalBottomSheet(
        onDismissRequest = onClosed,
        sheetState = state,
        shape = PaperShape,
        containerColor = RegisterColors.page,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = null,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 8.dp).padding(top = 12.dp, bottom = 16.dp)) {
            Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = RegisterColors.onBackdrop,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                BarIcon(DesignR.drawable.ic_close, stringResource(R.string.tasks_close), close)
            }
            content(close)
        }
    }
}

/** Gewählt: in der Farbe des Kopfes, mit Haken. */
@Composable
internal fun ChoiceRow(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, @DrawableRes icon: Int? = null) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(if (selected) scheme.primaryContainer else RegisterColors.page)
            .selectable(selected, role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = text,
            style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        val shown = if (selected) DesignR.drawable.ic_check else icon
        if (shown != null) {
            Icon(painterResource(shown), null, tint = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant)
        }
    }
}

/** Gilt schon beim Tippen wie gewählt, wenn das Blatt mit dem Knopf oder der Eingabetaste zugeht. */
@Composable
internal fun NumberSheet(schedule: ScheduleForm, onPick: (Int) -> Unit, onClosed: () -> Unit) =
    ChoiceSheet(stringResource(R.string.tasks_every_title), onClosed) { close ->
        var number by rememberSaveable { mutableIntStateOf(schedule.every) }
        val done = {
            onPick(number)
            close()
        }
        NumberField(
            value = schedule.every,
            before = stringResource(R.string.tasks_every_prefix),
            after = stringResource(schedule.unit.plural),
            onChange = { number = it },
            onDone = done,
        )
        ApplyButton(done)
    }

@Composable
private fun ColumnScope.ApplyButton(onClick: () -> Unit) =
    MainButton(stringResource(R.string.tasks_pick), onClick, Modifier.align(Alignment.End).padding(top = 16.dp, end = 8.dp))

/** Die nächsten passenden Tage. Alles andere geht über den Kalender. */
@Composable
internal fun StartSheet(
    schedule: ScheduleForm,
    current: LocalDate?,
    title: String,
    onPick: (LocalDate) -> Unit,
    onCalendar: () -> Unit,
    onClosed: () -> Unit,
) = ChoiceSheet(title, onClosed) { close ->
    val offered = remember(schedule) { schedule.offeredStarts() }
    (offered + listOfNotNull(current)).distinct().sorted().forEach { day ->
        ChoiceRow(
            text = dayText(day, schedule.today).replaceFirstChar { it.titlecase() },
            selected = day == current,
            onClick = {
                if (day != current) onPick(day)
                close()
            },
        )
    }
    ChoiceRow(
        text = stringResource(R.string.tasks_start_other),
        selected = false,
        onClick = onCalendar,
        modifier = Modifier.padding(top = 10.dp),
        icon = DesignR.drawable.ic_next,
    )
}

/** So viele Kategorien stehen mindestens zur Wahl, notfalls gängige Vorschläge. */
private const val MIN_CATEGORIES = 4

@Composable
internal fun CategorySheet(known: List<String>, category: String, onPick: (String) -> Unit, onClosed: () -> Unit) {
    var adding by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(if (adding) R.string.tasks_category_name else R.string.tasks_category)
    ChoiceSheet(title, onClosed) { close ->
        val pick = { name: String ->
            onPick(name)
            close()
        }
        if (adding) {
            NewCategory(pick)
            return@ChoiceSheet
        }
        val common = listOf(
            R.string.tasks_category_home, R.string.tasks_category_car, R.string.tasks_category_garden, R.string.tasks_category_health,
        ).map { stringResource(it) }
        val own = (known + category).filter { it.isNotBlank() }.distinct()
        ChoiceRow(stringResource(R.string.tasks_category_none), selected = category.isBlank(), onClick = { pick("") })
        (own + common.filter { it !in own }.take((MIN_CATEGORIES - own.size).coerceAtLeast(0))).forEach { name ->
            ChoiceRow(name, selected = name == category, onClick = { pick(name) })
        }
        ChoiceRow(
            text = stringResource(R.string.tasks_category_name),
            selected = false,
            onClick = { adding = true },
            modifier = Modifier.padding(top = 10.dp),
            icon = DesignR.drawable.ic_add,
        )
    }
}

@Composable
private fun ColumnScope.NewCategory(onPick: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    var name by rememberSaveable { mutableStateOf("") }
    val done: () -> Unit = { if (name.isNotBlank()) onPick(name.trim()) else focus.requestFocus() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).focusRequester(focus),
        label = { Text(stringResource(R.string.tasks_category_hint)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.large,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { done() }),
    )
    ApplyButton(done)
}
