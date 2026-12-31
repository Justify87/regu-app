package io.github.justify87.regu.core.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Zugang zu den gespeicherten Aufgaben. Wie gespeichert wird, weiß nur `:core:data`. */
interface TaskRepository {
    val tasks: Flow<List<Task>>

    /** Alle Tage, an denen die Aufgabe erledigt wurde, der jüngste zuerst. */
    fun history(taskId: Long): Flow<List<LocalDate>>

    suspend fun add(input: TaskInput)

    /**
     * Ändert eine Aufgabe. Ein anderer Tag bei "zuletzt erledigt" berichtigt den jüngsten Eintrag.
     * Einträge danach fallen weg, sonst wäre der neue Tag nicht der letzte.
     */
    suspend fun update(taskId: Long, input: TaskInput)

    /** Liefert, was [restore] braucht, oder `null`, wenn es die Aufgabe nicht mehr gibt. */
    suspend fun delete(taskId: Long): DeletedTask?

    suspend fun restore(task: DeletedTask)

    /** Liefert die Kennung für [undo] oder `null`, wenn die Aufgabe an [day] schon erledigt war. */
    suspend fun complete(taskId: Long, day: LocalDate): Long?

    /**
     * Nimmt die Erledigung an [day] zurück. Liefert `false`, wenn sie der einzige Eintrag ist:
     * Ohne Eintrag gäbe es keinen Tag, ab dem gerechnet wird.
     */
    suspend fun uncomplete(taskId: Long, day: LocalDate): Boolean

    /** Nimmt genau diese eine Erledigung zurück. */
    suspend fun undo(completionId: Long)
}
