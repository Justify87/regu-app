package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.Task
import io.github.justify87.regu.core.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTaskRepository(private val dao: TaskDao) : TaskRepository {
    override val tasks: Flow<List<Task>> =
        dao.observeAll().map { entities -> entities.map(TaskEntity::toDomain) }

    override suspend fun add(title: String) = dao.insert(TaskEntity(title = title))
}
