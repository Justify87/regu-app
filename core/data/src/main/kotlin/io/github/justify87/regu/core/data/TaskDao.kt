package io.github.justify87.regu.core.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal interface TaskDao {
    // Jede Aufgabe hat mindestens eine Erledigung, siehe insertWithFirstDay und MIGRATION_1_2.
    @Query(
        """
        SELECT t.id, t.title, t.intervalDays, MAX(c.day) AS lastDay
        FROM tasks t JOIN completions c ON c.taskId = t.id
        GROUP BY t.id ORDER BY t.id
        """,
    )
    fun observeAll(): Flow<List<TaskWithLastDay>>

    @Query("SELECT day FROM completions WHERE taskId = :taskId ORDER BY day DESC")
    fun observeDays(taskId: Long): Flow<List<Long>>

    @Insert
    suspend fun insert(task: TaskEntity): Long

    /** Liefert -1, wenn es an diesem Tag schon eine Erledigung gibt. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(completion: CompletionEntity): Long

    @Transaction
    suspend fun insertWithFirstDay(task: TaskEntity, day: Long) {
        val taskId = insert(task)
        insert(CompletionEntity(taskId = taskId, day = day))
    }

    @Query("DELETE FROM completions WHERE id = :id")
    suspend fun deleteCompletion(id: Long)
}
