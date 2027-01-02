package io.github.justify87.regu.core.domain

/** Sicherung aller Aufgaben und Einstellungen in eine Datei, die der Nutzer selbst auswählt. */
interface Backup {
    /** Schreibt alles nach [file] und liefert die Anzahl der Aufgaben, `null` bei einem Fehler. */
    suspend fun export(file: String): Int?

    /** Liest und prüft die Datei, ändert aber noch nichts. */
    suspend fun read(file: String): BackupContent

    /**
     * Bei den Aufgaben alles oder nichts: Scheitert der Import, bleibt der alte Stand.
     * Die Einstellungen gelten nur mit [replace] oder wenn die App noch leer war.
     */
    suspend fun import(content: BackupContent.Tasks, replace: Boolean)
}

sealed interface BackupContent {
    /** Sicherungen bis M12 enthalten keine [settings], bis M14 keine [looks], je Name einer Kategorie. */
    data class Tasks(
        val tasks: List<TaskRecord>,
        val settings: UserSettings? = null,
        val looks: Map<String, CategoryLook> = emptyMap(),
    ) : BackupContent

    /** Keine oder eine beschädigte Regu-Sicherung, oder nicht lesbar. */
    data object Unreadable : BackupContent

    /** Von einer neueren Regu-Version geschrieben. */
    data object TooNew : BackupContent
}
