package io.github.justify87.regu.core.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Zugang zu den gespeicherten Aufgaben. Wie gespeichert wird, weiß nur `:core:data`. */
interface TaskRepository {
    val tasks: Flow<List<Task>>

    /** Alle Tage, an denen die Aufgabe erledigt wurde, der jüngste zuerst. */
    fun history(taskId: Long): Flow<List<LocalDate>>

    /** [TaskInput.rule] darf hier nicht fehlen. */
    suspend fun add(input: TaskInput)

    /** Ändert die Aufgabe. Der Verlauf bleibt, wie er ist. */
    suspend fun update(taskId: Long, input: TaskInput)

    /** Liefert, was [restore] braucht, oder `null`, wenn es die Aufgabe nicht mehr gibt. */
    suspend fun delete(taskId: Long): DeletedTask?

    suspend fun restore(task: DeletedTask)

    /** Icon und Farbe je Name einer Kategorie. Behält auch, was gerade keine Aufgabe trägt, damit das Rückgängig alles wiederbringt. */
    val looks: Flow<Map<String, CategoryLook>>

    /**
     * Umbenennen, Zusammenlegen und Entfernen von Kategorien. `null` heißt ohne Kategorie.
     * [looks] ändert im selben Schritt Icon und Farbe, mit `null` verschwinden sie.
     */
    suspend fun setCategory(taskIds: Collection<Long>, category: String?, looks: Map<String, CategoryLook?> = emptyMap())

    /** Hakt den nächsten Termin ab, auch vorzeitig. Liefert die Kennung für [undo] oder `null`, wenn sie an [day] schon erledigt war. */
    suspend fun complete(taskId: Long, day: LocalDate): Long?

    /** Trägt einen vergessenen Tag nach. Der nächste Termin rückt nur weiter, wenn der Tag zu ihm gehört. */
    suspend fun backfill(taskId: Long, day: LocalDate): Long?

    /** Nimmt die Erledigung an [day] zurück, der Termin davor ist wieder offen. */
    suspend fun uncomplete(taskId: Long, day: LocalDate)

    /** Nimmt genau diese eine Erledigung zurück. */
    suspend fun undo(completionId: Long)
}
