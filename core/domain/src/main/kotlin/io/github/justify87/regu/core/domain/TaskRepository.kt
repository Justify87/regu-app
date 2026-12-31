package io.github.justify87.regu.core.domain

import kotlinx.coroutines.flow.Flow

/** Zugang zu den gespeicherten Aufgaben. Wie gespeichert wird, weiß nur `:core:data`. */
interface TaskRepository {
    val tasks: Flow<List<Task>>

    suspend fun add(title: String)
}
