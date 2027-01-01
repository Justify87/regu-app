package io.github.justify87.regu.core.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.TaskRecord
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
internal interface TaskDao {
    @Query(
        """
        SELECT t.id, t.title, t.intervalDays, t.category, t.firstDue, MAX(c.day) AS lastDay
        FROM tasks t LEFT JOIN completions c ON c.taskId = t.id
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

    @Query(
        "UPDATE tasks SET title = :title, intervalDays = :intervalDays, category = :category, firstDue = :firstDue " +
            "WHERE id = :id",
    )
    suspend fun updateTask(id: Long, title: String, intervalDays: Int, category: String?, firstDue: Long)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("DELETE FROM completions WHERE id = :id")
    suspend fun deleteCompletion(id: Long)

    @Query("DELETE FROM completions WHERE taskId = :taskId AND day = :day")
    suspend fun deleteDay(taskId: Long, day: Long)

    @Query("DELETE FROM completions WHERE taskId = :taskId AND day >= :day")
    suspend fun deleteDaysFrom(taskId: Long, day: Long)

    /** Mit [id] 0 vergibt die Datenbank eine neue Kennung. */
    @Transaction
    suspend fun insertRecord(record: TaskRecord, id: Long = 0) {
        val taskId = insert(TaskEntity(id, record.title, record.intervalDays, record.category, record.firstDue.toEpochDay()))
        record.history.forEach { insert(CompletionEntity(taskId = taskId, day = it.toEpochDay())) }
    }

    @Transaction
    suspend fun update(id: Long, input: TaskInput) {
        updateTask(id, input.title, input.intervalDays, input.category, input.firstDue.toEpochDay())
        val lastDay = input.lastDone?.toEpochDay() ?: return
        val current = days(id).firstOrNull()
        if (current == lastDay) return
        if (current != null) deleteDaysFrom(id, minOf(current, lastDay))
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
        TaskRecord(title, intervalDays, category, LocalDate.ofEpochDay(firstDue), days(id).map(LocalDate::ofEpochDay))
}
