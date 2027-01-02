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

/**
 * Wiederholungsregeln (M09) statt einer Zahl von Tagen, wie `Recurrence.ofDays`: 30 Tage werden ein Monat, 7 eine
 * Woche. Der nächste Termin bleibt. Weil er nun fehlen darf, braucht es eine neue Tabelle. Room schaltet die
 * Fremdschlüssel erst nach dem Umbau ein, das Löschen der alten nimmt den Verlauf also nicht mit.
 */
internal val MIGRATION_5_6 = object : Migration(5, 6) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE `tasks_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, " +
                "`category` TEXT, `note` TEXT, `dueOn` INTEGER, `start` INTEGER NOT NULL, `unit` TEXT NOT NULL, " +
                "`every` INTEGER NOT NULL, `weekdays` INTEGER NOT NULL, `monthDays` INTEGER NOT NULL, " +
                "`ordinal` INTEGER, `months` INTEGER NOT NULL, `until` INTEGER, `counted` INTEGER NOT NULL)",
        )
        // Tag 0 war ein Donnerstag, darum + 3.
        val weekday = "1 << ((`firstDue` + 3) % 7)"
        val monthDay = "1 << (CAST(strftime('%d', `firstDue` * 86400, 'unixepoch') AS INTEGER) - 1)"
        fun byUnit(month: String, week: String, day: String) =
            "CASE WHEN `intervalDays` % 30 = 0 THEN $month WHEN `intervalDays` % 7 = 0 THEN $week ELSE $day END"
        connection.execSQL(
            "INSERT INTO `tasks_new` (`id`, `title`, `category`, `dueOn`, `start`, `unit`, `every`, `weekdays`, " +
                "`monthDays`, `months`, `counted`) SELECT `id`, `title`, `category`, `firstDue`, `firstDue`, " +
                byUnit("'MONTH'", "'WEEK'", "'DAY'") + ", " +
                byUnit("`intervalDays` / 30", "`intervalDays` / 7", "`intervalDays`") + ", " +
                byUnit("0", weekday, "0") + ", " + byUnit(monthDay, "0", "0") + ", 0, 0 FROM `tasks`",
        )
        connection.execSQL("DROP TABLE `tasks`")
        connection.execSQL("ALTER TABLE `tasks_new` RENAME TO `tasks`")
    }
}

/** Icons (M15). Vorhandene Aufgaben und Kategorien haben zunächst keins. */
internal val MIGRATION_6_7 = object : Migration(6, 7) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE `tasks` ADD COLUMN `motif` TEXT")
        connection.execSQL("ALTER TABLE `tasks` ADD COLUMN `iconStyle` TEXT")
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `categories` (`name` TEXT NOT NULL, `motif` TEXT NOT NULL, `iconStyle` TEXT, " +
                "`color` TEXT NOT NULL, PRIMARY KEY(`name`))",
        )
    }
}
