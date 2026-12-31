package io.github.justify87.regu.feature.tasks.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.justify87.regu.feature.tasks.R

@Composable
internal fun TaskListRoute(viewModel: TaskListViewModel = metroViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TaskListScreen(state = state, onAction = viewModel::onAction)
}

/** Bewusst schlicht: beweist nur den Weg vom Speichern bis zur Anzeige. Das Design kommt in M03. */
@Composable
internal fun TaskListScreen(state: TaskListUiState, onAction: (TaskListAction) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.tasks_title),
                style = MaterialTheme.typography.displaySmall,
            )
            AddTaskRow(onAdd = { onAction(TaskListAction.AddTask(it)) })
            when (state) {
                TaskListUiState.Loading -> Unit
                is TaskListUiState.Ready ->
                    if (state.tasks.isEmpty()) {
                        Text(stringResource(R.string.tasks_empty))
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(state.tasks, key = { it.id }) { task ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Text(text = task.title, modifier = Modifier.padding(20.dp))
                                }
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun AddTaskRow(onAdd: (String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    val submit = {
        if (title.isNotBlank()) {
            onAdd(title)
            title = ""
        }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.weight(1f),
            label = { Text(stringResource(R.string.tasks_new_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
        )
        Button(onClick = submit, enabled = title.isNotBlank()) {
            Text(stringResource(R.string.tasks_save))
        }
    }
}
