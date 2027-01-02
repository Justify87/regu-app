package io.github.justify87.regu.core.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Sichert von selbst in einen Ordner, den der Nutzer einmal auswählt. */
interface AutoBackup {
    val state: Flow<AutoBackupState>

    /** Sichert ab jetzt nach [folder], das erste Mal sofort. `false`, wenn Android den Ordner nicht dauerhaft freigibt. */
    suspend fun use(folder: String): Boolean

    /** Die vorhandenen Dateien bleiben liegen. */
    suspend fun stop()

    /** Kehrt sofort zurück und sichert nebenher, falls sich seit dem letzten Mal etwas geändert hat. */
    fun saveIfChanged()

    /** Der Nutzer weiß, dass es nicht geklappt hat. */
    suspend fun failureSeen()
}

/** [folder] ist der Name des Ordners, `null` heißt ausgeschaltet. */
data class AutoBackupState(
    val folder: String? = null,
    val last: LocalDate? = null,
    val failed: Boolean = false,
    val failureSeen: Boolean = false,
)
