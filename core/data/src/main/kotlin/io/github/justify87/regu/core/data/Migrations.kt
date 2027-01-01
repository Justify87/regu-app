package io.github.justify87.regu.core.data

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import java.time.LocalDate

/** Aufgaben aus Version 1 hatten keinen Rhythmus: alle 7 Tage, zuletzt erledigt heute (D016). */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val today = LocalDate.now().toEpochDay()
        connection.execSQL("ALTER TABLE `tasks` ADD COLUMN `intervalDays` INTEGER NOT NULL DEFAULT 7")
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `completions` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`taskId` INTEGER NOT NULL, `day` INTEGER NOT NULL, " +
                "FOREIGN KEY(`taskId`) REFERENCES `tasks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        connection.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_completions_taskId_day` " +
                "ON `completions` (`taskId`, `day`)",
        )
        connection.execSQL("INSERT INTO `completions` (`taskId`, `day`) SELECT `id`, $today FROM `tasks`")
    }
}

/** Kategorien (M04). Vorhandene Aufgaben haben zunächst keine. */
internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `tasks` ADD COLUMN `category` TEXT")
    }
}

/**
 * Erster Termin (M08). Bisher hatte jede Aufgabe mindestens eine Erledigung. Nimmt man die letzte davon
 * zurück, gilt die Aufgabe wieder als fällig, und zwar seit dem ältesten bekannten Tag.
 */
internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `tasks` ADD COLUMN `firstDue` INTEGER NOT NULL DEFAULT 0")
        connection.execSQL(
            "UPDATE `tasks` SET `firstDue` = COALESCE(" +
                "(SELECT MIN(`day`) FROM `completions` WHERE `taskId` = `tasks`.`id`), ${LocalDate.now().toEpochDay()})",
        )
    }
}

/** Fester Takt (D033): `firstDue` wird zum nächsten offenen Termin. Er bleibt genau der, der bisher zu sehen war. */
internal val MIGRATION_4_5 = object : Migration(4, 5) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `completions` ADD COLUMN `dueBefore` INTEGER")
        connection.execSQL(
            "UPDATE `tasks` SET `firstDue` = COALESCE(" +
                "(SELECT MAX(`day`) FROM `completions` WHERE `taskId` = `tasks`.`id`) + `intervalDays`, `firstDue`)",
        )
    }
}
