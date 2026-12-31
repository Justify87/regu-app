package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.DeletedTask
import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskInput
import io.github.justify87.regu.core.domain.TaskRecord
import io.github.justify87.regu.core.domain.TaskRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTaskRepository(private val dao: TaskDao) : TaskRepository {
    override val tasks: Flow<List<Task>> =
        dao.observeAll().map { rows -> rows.map(TaskWithLastDay::toDomain) }

    override fun history(taskId: Long): Flow<List<LocalDate>> =
        dao.observeDays(taskId).map { days -> days.map(LocalDate::ofEpochDay) }

    override suspend fun add(input: TaskInput) =
        dao.insertRecord(TaskRecord(input.title, input.intervalDays, input.category, listOf(input.lastDone)))

    override suspend fun update(taskId: Long, input: TaskInput) =
        dao.update(taskId, input.title, input.intervalDays, input.category, input.lastDone.toEpochDay())

    override suspend fun delete(taskId: Long): DeletedTask? = dao.delete(taskId)

    override suspend fun restore(task: DeletedTask) = dao.insertRecord(task.record, task.id)

    override suspend fun complete(taskId: Long, day: LocalDate): Long? =
        dao.insert(CompletionEntity(taskId = taskId, day = day.toEpochDay())).takeIf { it != -1L }

    override suspend fun uncomplete(taskId: Long, day: LocalDate): Boolean =
        dao.uncomplete(taskId, day.toEpochDay())

    override suspend fun undo(completionId: Long) = dao.deleteCompletion(completionId)
}
