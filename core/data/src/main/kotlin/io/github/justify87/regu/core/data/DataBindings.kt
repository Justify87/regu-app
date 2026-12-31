package io.github.justify87.regu.core.data

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.TaskRepository
import io.github.justify87.regu.core.domain.Today

/** Meldet Datenbank, Sicherung und Kalendertag an. Nach außen sichtbar sind nur die Schnittstellen. */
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
}
