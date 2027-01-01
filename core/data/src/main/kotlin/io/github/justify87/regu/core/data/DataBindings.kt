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
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today

/** Meldet Datenbank, Sicherung, Einstellungen und Kalendertag an. Nach außen sichtbar sind nur die Schnittstellen. */
@BindingContainer
@ContributesTo(AppScope::class)
object DataBindings {
    @Provides
    @SingleIn(AppScope::class)
    internal fun provideDatabase(context: Context): ReguDatabase = ReguDatabase.open(context)

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideTaskRepository(database: ReguDatabase): TaskRepository =
        RoomTaskRepository(database.taskDao())

    @Provides
    @SingleIn(AppScope::class)
    internal fun provideBackup(database: ReguDatabase, context: Context): Backup =
        FileBackup(database.taskDao(), context.contentResolver)

    @Provides
    @SingleIn(AppScope::class)
    fun provideToday(context: Context): Today = SystemToday(context)

    /** Eine beschädigte Datei kostet nur die Einstellungen, nicht den Start der App. */
    @Provides
    @SingleIn(AppScope::class)
    fun provideSettings(context: Context): Settings = StoredSettings(
        PreferenceDataStoreFactory.create(ReplaceFileCorruptionHandler { emptyPreferences() }) {
            context.preferencesDataStoreFile("settings")
        },
    )
}
