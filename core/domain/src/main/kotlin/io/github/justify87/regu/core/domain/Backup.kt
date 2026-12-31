package io.github.justify87.regu.core.domain

/** Sicherung aller Aufgaben in eine Datei, die der Nutzer selbst auswählt. */
interface Backup {
    /** Schreibt alle Aufgaben nach [file] und liefert ihre Anzahl, `null` bei einem Fehler. */
    suspend fun export(file: String): Int?

    /** Liest und prüft die Datei, ändert aber noch nichts. */
    suspend fun read(file: String): BackupContent

    /** Alles oder nichts: Scheitert der Import, bleibt der alte Stand. */
    suspend fun import(tasks: List<TaskRecord>, replace: Boolean)
}

sealed interface BackupContent {
    data class Tasks(val tasks: List<TaskRecord>) : BackupContent

    /** Keine oder eine beschädigte Regu-Sicherung, oder nicht lesbar. */
    data object Unreadable : BackupContent

    /** Von einer neueren Regu-Version geschrieben. */
    data object TooNew : BackupContent
}
