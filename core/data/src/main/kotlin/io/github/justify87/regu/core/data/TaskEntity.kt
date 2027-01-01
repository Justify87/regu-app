package io.github.justify87.regu.core.data

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import io.github.justify87.regu.core.domain.Task
import java.time.LocalDate

@Entity(tableName = "tasks")
internal data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val intervalDays: Int,
    val category: String? = null,
    /** Tage seit 1970. Zählt nur, solange es keine Erledigung gibt. */
    val firstDue: Long,
)

/** Eine Erledigung. [day] ist ein Kalendertag (Tage seit 1970), bewusst kein Zeitstempel. */
@Entity(
    tableName = "completions",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["taskId", "day"], unique = true)],
)
internal data class CompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val day: Long,
)

internal data class TaskWithLastDay(
    val id: Long,
    val title: String,
    val intervalDays: Int,
    val category: String?,
    val firstDue: Long,
    val lastDay: Long?,
)

internal fun TaskWithLastDay.toDomain() = Task(
    id = id,
    title = title,
    intervalDays = intervalDays,
    lastDone = lastDay?.let(LocalDate::ofEpochDay),
    firstDue = LocalDate.ofEpochDay(firstDue),
    category = category,
)
