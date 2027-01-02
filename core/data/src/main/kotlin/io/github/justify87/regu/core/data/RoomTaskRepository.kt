package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.CategoryLook
import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.TaskRecord
import io.github.justify87.regu.core.domain.TaskRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal class RoomTaskRepository(private val dao: TaskDao, private val settings: Settings) : TaskRepository {
    override val tasks: Flow<List<Task>> =
        dao.observeAll().map { rows -> rows.map(TaskWithLastDay::toDomain) }

    override fun history(taskId: Long): Flow<List<LocalDate>> =
        dao.observeDays(taskId).map { days -> days.map(LocalDate::ofEpochDay) }

    override suspend fun add(input: TaskInput) {
        val rule = requireNotNull(input.rule) { "Neue Aufgabe ohne Regel" }
        dao.insertRecord(TaskRecord(input.title, rule, input.category, rule.start, history = emptyList(), input.note, input.icon))
    }

    override suspend fun update(taskId: Long, input: TaskInput) = dao.update(taskId, input)

    override suspend fun delete(taskId: Long): DeletedTask? = dao.delete(taskId)

    override suspend fun restore(task: DeletedTask) = dao.insertRecord(task.record, task.id)

    override val looks: Flow<Map<String, CategoryLook>> = dao.observeLooks().map { rows -> rows.associate { it.name to it.toDomain() } }

    override suspend fun setCategory(taskIds: Collection<Long>, category: String?, looks: Map<String, CategoryLook?>) =
        dao.setCategory(taskIds, category, looks)

    override suspend fun complete(taskId: Long, day: LocalDate): Long? = dao.complete(taskId, day, always = true, pauses())

    override suspend fun backfill(taskId: Long, day: LocalDate): Long? = dao.complete(taskId, day, always = false, pauses())

    private suspend fun pauses() = settings.current.first().pauses

    override suspend fun uncomplete(taskId: Long, day: LocalDate) {
        dao.completionOn(taskId, day.toEpochDay())?.let { dao.takeBack(it) }
    }

    override suspend fun undo(completionId: Long) {
        dao.completion(completionId)?.let { dao.takeBack(it) }
    }
}
