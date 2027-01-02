package io.github.justify87.regu.core.data

import android.content.ContentResolver
import android.net.Uri
import io.github.justify87.regu.core.domain.Backup
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.Settings
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Mehr hat keine echte Sicherung. Schützt davor, versehentlich ein Video einzulesen. */
private const val MAX_BYTES = 10 * 1024 * 1024

internal class FileBackup(private val dao: TaskDao, private val settings: Settings, private val files: ContentResolver) : Backup {
    override suspend fun export(file: String): Int? = withContext(Dispatchers.IO) {
        val all = dao.everything()
        val text = BackupFormat.encode(all, settings.current.first())
        attempt {
            // "wt" kürzt eine vorhandene, längere Datei. Sonst bliebe hinten alter Inhalt stehen.
            val stream = files.openOutputStream(Uri.parse(file), "wt") ?: throw IOException("Keine Datei")
            stream.use { it.write(text.toByteArray()) }
            all.tasks.size
        }
    }

    override suspend fun read(file: String): BackupContent = withContext(Dispatchers.IO) {
        val bytes = attempt { files.openInputStream(Uri.parse(file))?.use { it.readNBytes(MAX_BYTES + 1) } }
        if (bytes == null || bytes.size > MAX_BYTES) BackupContent.Unreadable
        else BackupFormat.decode(bytes.decodeToString())
    }

    override suspend fun import(content: BackupContent.Tasks, replace: Boolean) {
        val wasEmpty = dao.allTasks().isEmpty()
        dao.importAll(Everything(content.tasks, content.looks), replace)
        val restored = content.settings
        if (restored != null && (replace || wasEmpty)) settings.change { restored }
    }

    /** Speicherort weg, voll oder nicht erlaubt: für den Nutzer dasselbe, es hat nicht geklappt. */
    private inline fun <T> attempt(block: () -> T): T? = try {
        block()
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}
