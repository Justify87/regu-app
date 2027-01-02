package io.github.justify87.regu.core.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/** Meldet Datenbank, Sicherung, Einstellungen und Kalendertag an. Nach außen sichtbar sind nur die Schnittstellen. */
@BindingContainer
@ContributesTo(AppScope::class)
object DataBindings {
    @Provides
    @SingleIn(AppScope::class)
    internal fun provideDatabase(context: Context): ReguDatabase = ReguDatabase.open(context)

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideTaskRepository(database: ReguDatabase, settings: Settings): TaskRepository =
        RoomTaskRepository(database.taskDao(), settings)

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideBackup(database: ReguDatabase, settings: Settings, context: Context): Backup =
        FileBackup(database.taskDao(), settings, context.contentResolver)

    /** Eigener Scope: Die Sicherung läuft weiter, wenn die Seite schon geschlossen ist. */
    @Provides
    @SingleIn(AppScope::class)
    internal fun provideAutoBackup(
        database: ReguDatabase,
        settings: StoredSettings,
        today: Today,
        context: Context,
    ): AutoBackup = FolderBackup(database.taskDao(), settings, settings.store, today, context.contentResolver, CoroutineScope(SupervisorJob()))

    @Provides
    @SingleIn(AppScope::class)
    fun provideToday(context: Context, settings: Settings): Today = SystemToday(context, settings)

    /** Eine beschädigte Datei kostet nur die Einstellungen, nicht den Start der App. */
    @Provides
    @SingleIn(AppScope::class)
    internal fun provideStoredSettings(context: Context): StoredSettings = StoredSettings(
        PreferenceDataStoreFactory.create(ReplaceFileCorruptionHandler { emptyPreferences() }) {
            context.preferencesDataStoreFile("settings")
        },
    )

    @Provides
    internal fun provideSettings(stored: StoredSettings): Settings = stored
}
