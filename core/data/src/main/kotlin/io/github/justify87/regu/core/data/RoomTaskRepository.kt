package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTaskRepository(private val dao: TaskDao) : TaskRepository {
    override val tasks: Flow<List<Task>> =
        dao.observeAll().map { rows -> rows.map(TaskWithLastDay::toDomain) }

    override fun history(taskId: Long): Flow<List<LocalDate>> =
        dao.observeDays(taskId).map { days -> days.map(LocalDate::ofEpochDay) }

    override suspend fun add(title: String, intervalDays: Int, lastDone: LocalDate) =
        dao.insertWithFirstDay(
            TaskEntity(title = title, intervalDays = intervalDays),
            lastDone.toEpochDay(),
        )

    override suspend fun complete(taskId: Long, day: LocalDate): Long? =
        dao.insert(CompletionEntity(taskId = taskId, day = day.toEpochDay())).takeIf { it != -1L }

    override suspend fun undo(completionId: Long) = dao.deleteCompletion(completionId)
}
