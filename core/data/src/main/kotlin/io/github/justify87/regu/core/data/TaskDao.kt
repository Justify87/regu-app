package io.github.justify87.regu.core.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.TaskRecord
import io.github.justify87.regu.core.domain.countsFor
import io.github.justify87.regu.core.domain.nextDue
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
internal interface TaskDao {
    @Query(
        """
        SELECT t.id, t.title, t.intervalDays, t.category, t.firstDue AS dueOn, MAX(c.day) AS lastDay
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
        "UPDATE tasks SET title = :title, intervalDays = :intervalDays, category = :category, firstDue = :dueOn " +
            "WHERE id = :id",
    )
    suspend fun updateTask(id: Long, title: String, intervalDays: Int, category: String?, dueOn: Long)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("UPDATE tasks SET firstDue = :dueOn WHERE id = :id")
    suspend fun setDue(id: Long, dueOn: Long)

    @Query("SELECT * FROM completions WHERE id = :id")
    suspend fun completion(id: Long): CompletionEntity?

    @Query("SELECT * FROM completions WHERE taskId = :taskId AND day = :day")
    suspend fun completionOn(taskId: Long, day: Long): CompletionEntity?

    @Query("DELETE FROM completions WHERE id = :id")
    suspend fun deleteCompletion(id: Long)

    /** Mit [always] zählt der Tag immer für den nächsten Termin, sonst nur, wenn er dazu passt. */
    @Transaction
    suspend fun complete(taskId: Long, day: LocalDate, always: Boolean): Long? {
        val task = task(taskId) ?: return null
        val id = insert(CompletionEntity(taskId = taskId, day = day.toEpochDay(), dueBefore = task.dueOn))
        if (id == -1L) return null
        val due = LocalDate.ofEpochDay(task.dueOn)
        if (always || countsFor(due, task.intervalDays, day)) {
            setDue(taskId, nextDue(due, task.intervalDays, day).toEpochDay())
        }
        return id
    }

    /** Einträge von früher kennen ihren Termin nicht. Dann gilt der vorige im Takt. */
    @Transaction
    suspend fun takeBack(completion: CompletionEntity) {
        val task = task(completion.taskId) ?: return
        setDue(task.id, completion.dueBefore ?: (task.dueOn - task.intervalDays))
        deleteCompletion(completion.id)
    }

    /** Mit [id] 0 vergibt die Datenbank eine neue Kennung. */
    @Transaction
    suspend fun insertRecord(record: TaskRecord, id: Long = 0) {
        val taskId = insert(TaskEntity(id, record.title, record.intervalDays, record.category, record.dueOn.toEpochDay()))
        record.history.forEach { insert(CompletionEntity(taskId = taskId, day = it.toEpochDay())) }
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
        TaskRecord(title, intervalDays, category, LocalDate.ofEpochDay(dueOn), days(id).map(LocalDate::ofEpochDay))
}
