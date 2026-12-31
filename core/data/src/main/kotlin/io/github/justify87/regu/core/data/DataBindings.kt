package io.github.justify87.regu.core.data

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.github.justify87.regu.core.domain.TaskRepository

/** Meldet die Datenbank bei der App an. Nach außen sichtbar ist nur [TaskRepository]. */
@BindingContainer
@ContributesTo(AppScope::class)
object DataBindings {
    @Provides
    @SingleIn(AppScope::class)
    fun provideTaskRepository(context: Context): TaskRepository =
        RoomTaskRepository(ReguDatabase.open(context).taskDao())
}
