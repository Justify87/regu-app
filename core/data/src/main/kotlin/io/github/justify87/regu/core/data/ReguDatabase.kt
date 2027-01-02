package io.github.justify87.regu.core.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.Dispatchers

@Database(entities = [TaskEntity::class, CompletionEntity::class, CategoryEntity::class], version = 7)
internal abstract class ReguDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        fun open(context: Context, file: String = "regu.db"): ReguDatabase =
            Room.databaseBuilder<ReguDatabase>(context, file)
                .setDriver(AndroidSQLiteDriver())
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
    }
}
