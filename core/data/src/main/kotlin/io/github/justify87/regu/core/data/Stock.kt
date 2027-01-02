package io.github.justify87.regu.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.UserSettings
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/** Ein Bestand: Aufgaben und Einstellungen, die zusammengehören. Es gibt den echten und den des Testmodus. */
internal class Stock(context: Context, val database: ReguDatabase, val settings: StoredSettings) {
    val tasks: TaskRepository = RoomTaskRepository(database.taskDao(), settings)
    val backup: Backup = FileBackup(database.taskDao(), settings, context.contentResolver)
}

/** Beide Bestände. Der des Testmodus wird erst geöffnet, wenn ihn jemand benutzt. */
internal class Stocks(val real: Stock, val test: Stock, testMode: Flow<Boolean>) {
    val current: Flow<Stock> = testMode.distinctUntilChanged().map { if (it) test else real }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun <T> follow(flow: (Stock) -> Flow<T>): Flow<T> = current.flatMapLatest(flow)
}

/** Eine beschädigte Datei kostet nur ihren Inhalt, nicht den Start der App. */
internal fun Context.preferences(name: String): DataStore<Preferences> =
    PreferenceDataStoreFactory.create(ReplaceFileCorruptionHandler { emptyPreferences() }) { preferencesDataStoreFile(name) }

internal class CurrentTasks(private val stocks: Stocks) : TaskRepository {
    private suspend fun now() = stocks.current.first().tasks

    override val tasks: Flow<List<Task>> = stocks.follow { it.tasks.tasks }

    override fun history(taskId: Long): Flow<List<LocalDate>> = stocks.follow { it.tasks.history(taskId) }

    override suspend fun add(input: TaskInput) = now().add(input)

    override suspend fun update(taskId: Long, input: TaskInput) = now().update(taskId, input)

    override suspend fun delete(taskId: Long): DeletedTask? = now().delete(taskId)

    override suspend fun restore(task: DeletedTask) = now().restore(task)

    override val looks: Flow<Map<String, CategoryLook>> = stocks.follow { it.tasks.looks }

    override suspend fun setCategory(taskIds: Collection<Long>, category: String?, looks: Map<String, CategoryLook?>) =
        now().setCategory(taskIds, category, looks)

    override suspend fun complete(taskId: Long, day: LocalDate): Long? = now().complete(taskId, day)

    override suspend fun backfill(taskId: Long, day: LocalDate): Long? = now().backfill(taskId, day)

    override suspend fun uncomplete(taskId: Long, day: LocalDate) = now().uncomplete(taskId, day)

    override suspend fun undo(completionId: Long) = now().undo(completionId)
}

internal class CurrentSettings(private val stocks: Stocks) : Settings {
    override val current: Flow<UserSettings> = stocks.follow { it.settings.current }.distinctUntilChanged()

    override suspend fun change(change: (UserSettings) -> UserSettings) = stocks.current.first().settings.change(change)
}

internal class CurrentBackup(private val stocks: Stocks) : Backup {
    private suspend fun now() = stocks.current.first().backup

    override suspend fun export(file: String): Int? = now().export(file)

    override suspend fun read(file: String): BackupContent = now().read(file)

    override suspend fun import(content: BackupContent.Tasks, replace: Boolean) = now().import(content, replace)
}
