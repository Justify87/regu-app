package io.github.justify87.regu.core.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.Pause
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.TaskRecord
import io.github.justify87.regu.core.domain.countsFor
import io.github.justify87.regu.core.domain.dueAfter
import io.github.justify87.regu.core.domain.firstDue
import io.github.justify87.regu.core.domain.nextDue
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
internal interface TaskDao {
    @Query(
        """
        SELECT t.*, MAX(c.day) AS lastDay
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

    @Update
    suspend fun update(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("UPDATE tasks SET dueOn = :dueOn WHERE id = :id")
    suspend fun setDue(id: Long, dueOn: Long?)

    @Query("UPDATE tasks SET category = :category WHERE id = :id")
    suspend fun setCategory(id: Long, category: String?)

    @Transaction
    suspend fun setCategory(ids: Collection<Long>, category: String?, looks: Map<String, CategoryLook?>) {
        ids.forEach { setCategory(it, category) }
        looks.forEach { (name, look) -> if (look == null) deleteLook(name) else putLook(name, look) }
    }

    @Query("SELECT * FROM categories")
    fun observeLooks(): Flow<List<CategoryEntity>>

    /** Nur von Kategorien, die eine Aufgabe trägt. */
    @Query("SELECT * FROM categories WHERE name IN (SELECT category FROM tasks) ORDER BY name")
    suspend fun usedLooks(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(look: CategoryEntity)

    @Query("DELETE FROM categories WHERE name = :name")
    suspend fun deleteLook(name: String)

    @Query("DELETE FROM categories")
    suspend fun deleteAllLooks()

    suspend fun putLook(name: String, look: CategoryLook) =
        put(CategoryEntity(name, look.icon.motif, look.icon.style?.name, look.color.name))

    @Query("UPDATE completions SET dueBefore = :due WHERE taskId = :taskId AND day = :day")
    suspend fun setDueBefore(taskId: Long, day: Long, due: Long?)

    @Query("SELECT * FROM completions WHERE id = :id")
    suspend fun completion(id: Long): CompletionEntity?

    @Query("SELECT * FROM completions WHERE taskId = :taskId AND day = :day")
    suspend fun completionOn(taskId: Long, day: Long): CompletionEntity?

    @Query("SELECT * FROM completions WHERE day > :day ORDER BY day DESC")
    suspend fun completionsAfter(day: Long): List<CompletionEntity>

    @Query("DELETE FROM completions WHERE id = :id")
    suspend fun deleteCompletion(id: Long)

    /** Ohne neue Regel bleibt der Termin unangetastet, sonst beginnt der Takt neu. */
    @Transaction
    suspend fun update(id: Long, input: TaskInput) {
        val task = task(id)?.copy(
            title = input.title, category = input.category, note = input.note, motif = input.icon?.motif, iconStyle = input.icon?.style?.name,
        ) ?: return
        val rule = input.rule ?: return update(task)
        val last = days(id).firstOrNull()?.let(LocalDate::ofEpochDay)
        update(task.copy(rule = rule.toColumns(), dueOn = rule.firstDue(last)?.toEpochDay()))
        // Damit das Zurücknehmen zum neuen Takt passt und nicht zum alten.
        if (last != null && last >= rule.start) setDueBefore(id, last.toEpochDay(), rule.previous(last.plusDays(1))?.toEpochDay())
    }

    /**
     * Mit [always] zählt der Tag immer für den nächsten Termin, sonst nur, wenn er dazu passt.
     * Nach einer Pause ist das der verschobene. Gemerkt wird trotzdem der gespeicherte, damit das Zurücknehmen stimmt.
     */
    @Transaction
    suspend fun complete(taskId: Long, day: LocalDate, always: Boolean, pauses: List<Pause>): Long? {
        val task = task(taskId) ?: return null
        val id = insert(CompletionEntity(taskId = taskId, day = day.toEpochDay(), dueBefore = task.dueOn ?: ENDED))
        if (id == -1L) return null
        val rule = task.rule.toDomain()
        val due = rule.dueAfter(pauses, LocalDate.ofEpochDay(task.dueOn ?: return id), today = day)
        if (always || rule.countsFor(due, day)) setDue(taskId, rule.nextDue(due, day)?.toEpochDay())
        return id
    }

    /** War die Aufgabe schon beendet, bleibt sie es. Einträge von früher kennen ihren Termin nicht. Dann gilt der vorige im Takt, nach dem Ende der letzte. */
    @Transaction
    suspend fun takeBack(completion: CompletionEntity) {
        val task = task(completion.taskId) ?: return
        val before = if (completion.dueBefore == ENDED) task.dueOn else completion.dueBefore ?: task.dueBefore()
        if (before != null) setDue(task.id, before)
        deleteCompletion(completion.id)
    }

    /** Der jüngste Tag zuerst, damit am Ende der Termin vor dem ältesten gilt. */
    @Transaction
    suspend fun takeBackAfter(day: Long) = completionsAfter(day).forEach { takeBack(it) }

    private fun TaskEntity.dueBefore(): Long? {
        val next = dueOn ?: rule.until?.plus(1) ?: return null
        return rule.toDomain().previous(LocalDate.ofEpochDay(next))?.toEpochDay()
    }

    /** Mit [id] 0 vergibt die Datenbank eine neue Kennung. */
    @Transaction
    suspend fun insertRecord(record: TaskRecord, id: Long = 0) {
        val taskId = insert(
            TaskEntity(
                id, record.title, record.category, record.note, record.dueOn?.toEpochDay(), record.rule.toColumns(),
                record.icon?.motif, record.icon?.style?.name,
            ),
        )
        record.history.forEach { insert(CompletionEntity(taskId = taskId, day = it.toEpochDay())) }
    }

    @Transaction
    suspend fun delete(id: Long): DeletedTask? {
        val record = task(id)?.toRecord() ?: return null
        deleteTask(id)
        return DeletedTask(id, record)
    }

    @Transaction
    suspend fun everything() = Everything(allTasks().map { it.toRecord() }, usedLooks().associate { it.name to it.toDomain() })

    /** Ohne [replace] behält eine vorhandene Kategorie ihr Icon. */
    @Transaction
    suspend fun importAll(new: Everything, replace: Boolean) {
        if (replace) {
            deleteAllTasks()
            deleteAllLooks()
        }
        val kept = usedLooks().map { it.name }
        new.tasks.forEach { insertRecord(it) }
        new.looks.forEach { (name, look) -> if (name !in kept) putLook(name, look) }
    }

    private suspend fun TaskEntity.toRecord() = TaskRecord(
        title = title,
        rule = rule.toDomain(),
        category = category,
        dueOn = dueOn?.let(LocalDate::ofEpochDay),
        history = days(id).map(LocalDate::ofEpochDay),
        note = note,
        icon = icon(),
    )
}

/** Alles, was in der Datenbank steht, ohne Kennungen. */
internal data class Everything(val tasks: List<TaskRecord>, val looks: Map<String, CategoryLook>)
