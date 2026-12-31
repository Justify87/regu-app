package io.github.justify87.regu.core.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.TaskRecord
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
internal interface TaskDao {
    // Jede Aufgabe hat mindestens eine Erledigung. Dafür sorgen insertRecord, setLastDay und MIGRATION_1_2.
    @Query(
        """
        SELECT t.id, t.title, t.intervalDays, t.category, MAX(c.day) AS lastDay
        FROM tasks t JOIN completions c ON c.taskId = t.id
        GROUP BY t.id ORDER BY t.id
        """,
    )
    fun observeAll(): Flow<List<TaskWithLastDay>>

    @Query("SELECT day FROM completions WHERE taskId = :taskId ORDER BY day DESC")
    fun observeDays(taskId: Long): Flow<List<Long>>

    @Query("SELECT * FROM tasks ORDER BY id")
    suspend fun allTasks(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun task(id: Long): TaskEntity?

    @Query("SELECT day FROM completions WHERE taskId = :taskId ORDER BY day DESC")
    suspend fun days(taskId: Long): List<Long>

    @Insert
    suspend fun insert(task: TaskEntity): Long

    /** Liefert -1, wenn es an diesem Tag schon eine Erledigung gibt. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(completion: CompletionEntity): Long

    @Query("UPDATE tasks SET title = :title, intervalDays = :intervalDays, category = :category WHERE id = :id")
    suspend fun updateTask(id: Long, title: String, intervalDays: Int, category: String?)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("DELETE FROM completions WHERE id = :id")
    suspend fun deleteCompletion(id: Long)

    @Query("DELETE FROM completions WHERE taskId = :taskId AND day = :day")
    suspend fun deleteDay(taskId: Long, day: Long)

    /** Der einzige Eintrag bleibt stehen, sonst verschwände die Aufgabe aus [observeAll]. */
    @Transaction
    suspend fun uncomplete(taskId: Long, day: Long): Boolean {
        if (days(taskId).none { it != day }) return false
        deleteDay(taskId, day)
        return true
    }

    @Query("DELETE FROM completions WHERE taskId = :taskId AND day >= :day")
    suspend fun deleteDaysFrom(taskId: Long, day: Long)

    /** Mit [id] 0 vergibt die Datenbank eine neue Kennung. */
    @Transaction
    suspend fun insertRecord(record: TaskRecord, id: Long = 0) {
        val taskId = insert(TaskEntity(id, record.title, record.intervalDays, record.category))
        record.history.forEach { insert(CompletionEntity(taskId = taskId, day = it.toEpochDay())) }
    }

    @Transaction
    suspend fun update(id: Long, title: String, intervalDays: Int, category: String?, lastDay: Long) {
        updateTask(id, title, intervalDays, category)
        val current = days(id).firstOrNull() ?: return
        if (current == lastDay) return
        deleteDaysFrom(id, minOf(current, lastDay))
        insert(CompletionEntity(taskId = id, day = lastDay))
    }

    @Transaction
    suspend fun delete(id: Long): DeletedTask? {
        val record = task(id)?.toRecord() ?: return null
        deleteTask(id)
        return DeletedTask(id, record)
    }

    @Transaction
    suspend fun allRecords(): List<TaskRecord> = allTasks().map { it.toRecord() }

    @Transaction
    suspend fun importRecords(records: List<TaskRecord>, replace: Boolean) {
        if (replace) deleteAllTasks()
        records.forEach { insertRecord(it) }
    }

    private suspend fun TaskEntity.toRecord() =
        TaskRecord(title, intervalDays, category, days(id).map(LocalDate::ofEpochDay))
}
