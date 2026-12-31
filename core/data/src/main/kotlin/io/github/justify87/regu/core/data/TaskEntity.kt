package io.github.justify87.regu.core.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import io.github.justify87.regu.core.domain.Task

@Entity(tableName = "tasks")
internal data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
)

internal fun TaskEntity.toDomain() = Task(id = id, title = title)
