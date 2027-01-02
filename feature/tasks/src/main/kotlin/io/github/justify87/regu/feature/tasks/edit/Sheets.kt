package io.github.justify87.regu.feature.tasks.edit

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.feature.tasks.ApplyButton
import io.github.justify87.regu.feature.tasks.ChoiceRow
import io.github.justify87.regu.feature.tasks.ChoiceSheet
import io.github.justify87.regu.feature.tasks.R
import io.github.justify87.regu.feature.tasks.dayText
import io.github.justify87.regu.feature.tasks.icons.AppIcons
import io.github.justify87.regu.feature.tasks.icons.CategoryDisc
import java.time.LocalDate
import io.github.justify87.regu.core.designsystem.R as DesignR

/** Was gerade als Blatt von unten offen ist, immer nur eines. */
internal enum class Sheet { NUMBER, START, CATEGORY }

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
internal fun CategorySheet(known: List<String>, icons: AppIcons, category: String, onPick: (String) -> Unit, onClosed: () -> Unit) {
    var adding by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(if (adding) R.string.tasks_category_name else R.string.tasks_category)
    ChoiceSheet(title, onClosed) { close ->
        val pick = { name: String ->
            onPick(name)
            close()
        }
        if (adding) {
            CategoryNameField(onDone = pick)
            return@ChoiceSheet
        }
        val common = listOf(
            R.string.tasks_category_home, R.string.tasks_category_car, R.string.tasks_category_garden, R.string.tasks_category_health,
        ).map { stringResource(it) }
        val own = (known + category).filter { it.isNotBlank() }.distinct()
        ChoiceRow(stringResource(R.string.tasks_category_none), selected = category.isBlank(), onClick = { pick("") })
        (own + common.filter { it !in own }.take((MIN_CATEGORIES - own.size).coerceAtLeast(0))).forEach { name ->
            ChoiceRow(name, selected = name == category, onClick = { pick(name) }, start = { CategoryDisc(icons.looks[name], icons.style, 36.dp) })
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

/** Das Feld für einen neuen Namen. */
@Composable
private fun ColumnScope.CategoryNameField(onDone: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    var typed by rememberSaveable { mutableStateOf("") }
    val done: () -> Unit = { if (typed.isNotBlank()) onDone(typed.trim()) else focus.requestFocus() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = typed,
        onValueChange = { typed = it },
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
