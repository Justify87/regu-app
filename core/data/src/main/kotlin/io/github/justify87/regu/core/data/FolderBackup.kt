package io.github.justify87.regu.core.data

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.AutoBackupState
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.Today
import java.io.IOException
import java.security.MessageDigest
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** So viele Dateien bleiben im Ordner. */
private const val KEEP = 5
private const val NAME = "regu-auto-"
private const val ACCESS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

private val Folder = stringPreferencesKey("backupFolder")
private val FolderName = stringPreferencesKey("backupFolderName")

/** Die selbst angelegten Dateien, die neueste zuerst, eine je Zeile. Nur sie werden gelöscht. */
private val Files = stringPreferencesKey("backupFiles")
/** Halb geschriebene oder abgelöste Dateien, die noch weg müssen. */
private val Trash = stringPreferencesKey("backupTrash")
private val Last = stringPreferencesKey("backupLast")

/** Fingerabdruck des zuletzt gesicherten Inhalts. */
private val Print = stringPreferencesKey("backupPrint")
private val Failed = booleanPreferencesKey("backupFailed")
private val FailureSeen = booleanPreferencesKey("backupFailureSeen")

/** Daten ändern sich nur in der App. Darum genügt es, beim Verlassen zu sichern, ohne Dienst im Hintergrund. */
internal class FolderBackup(
    private val dao: TaskDao,
    private val settings: Settings,
    private val store: DataStore<Preferences>,
    private val today: Today,
    private val files: ContentResolver,
    private val scope: CoroutineScope,
) : AutoBackup {
    private val oneAtATime = Mutex()

    override val state: Flow<AutoBackupState> = store.data.map {
        if (it[Folder] == null) AutoBackupState()
        else AutoBackupState(it[FolderName].orEmpty(), it[Last]?.let(LocalDate::parse), it[Failed] ?: false, it[FailureSeen] ?: false)
    }.distinctUntilChanged()

    override suspend fun use(folder: String): Boolean = oneAtATime.withLock {
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(folder)
            attempt { files.takePersistableUriPermission(uri, ACCESS) } ?: return@withContext false
            val name = attempt { nameOf(uri) } ?: uri.lastPathSegment.orEmpty().substringAfterLast(':')
            val before = store.data.first()[Folder]
            store.edit {
                if (before != folder) it.forget()
                it[Folder] = folder
                it[FolderName] = name
            }
            if (before != null && before != folder) release(before)
            save()
            true
        }
    }

    override suspend fun stop() = oneAtATime.withLock {
        val before = store.data.first()[Folder]
        store.edit {
            it.forget()
            it.remove(Folder)
            it.remove(FolderName)
        }
        if (before != null) release(before)
    }

    override fun saveIfChanged() {
        scope.launch { oneAtATime.withLock { withContext(Dispatchers.IO) { save() } } }
    }

    override suspend fun failureSeen() {
        store.edit { it[FailureSeen] = true }
    }

    private suspend fun save() {
        val now = store.data.first()
        val folder = now[Folder] ?: return
        // Eine leere App soll keine gute Sicherung verdrängen.
        val all = dao.everything()
        if (all.tasks.isEmpty()) return
        val text = BackupFormat.encode(all, settings.current.first())
        val print = text.fingerprint()
        if (print == now[Print] && now[Failed] != true) return
        val day = today.observe().first().toString()
        clearTrash()
        attempt { clearShells(Uri.parse(folder), now[Files].lines()) }
        val new = attempt { create(Uri.parse(folder), "$NAME$day.json") }
        // Erst vormerken, dann schreiben: Beendet Android die App mittendrin, räumt das nächste Mal die halbe Datei weg.
        if (new != null) store.edit { it[Trash] = new }
        if (new == null || attempt { write(Uri.parse(new), text) } == null) {
            clearTrash()
            // Gemeldet wird einmal, nicht bei jedem Verlassen wieder.
            store.edit {
                if (it[Failed] != true) it[FailureSeen] = false
                it[Failed] = true
            }
            return
        }
        // Die Datei von heute wird nicht überschrieben, sondern erst jetzt durch die fertige neue ersetzt.
        val known = now[Files].lines()
        val older = if (now[Last] == day) known.drop(1) else known
        val keep = (listOf(new) + older).take(KEEP)
        store.edit {
            it[Files] = keep.joinToString("\n")
            it[Trash] = (known - keep.toSet()).joinToString("\n")
            it[Last] = day
            it[Print] = print
            it[Failed] = false
        }
        clearTrash()
    }

    private suspend fun clearTrash() {
        store.data.first()[Trash].lines().forEach { attempt { DocumentsContract.deleteDocument(files, Uri.parse(it)) } }
        store.edit { it.remove(Trash) }
    }

    /** Endet die App schon beim Anlegen, bleibt eine leere Datei zurück, von der sie nichts mehr weiß. */
    private fun clearShells(folder: Uri, known: List<String>) {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder))
        val columns = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_SIZE)
        val shells = files.query(children, columns, null, null)?.use {
            generateSequence { if (it.moveToNext()) it else null }
                .filter { row -> row.getString(1).startsWith(NAME) && !row.isNull(2) && row.getLong(2) == 0L }
                .map { row -> DocumentsContract.buildDocumentUriUsingTree(folder, row.getString(0)) }
                .toList()
        }
        shells.orEmpty().filter { it.toString() !in known }.forEach { attempt { DocumentsContract.deleteDocument(files, it) } }
    }

    private fun create(folder: Uri, name: String): String {
        val parent = DocumentsContract.buildDocumentUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder))
        return DocumentsContract.createDocument(files, parent, "application/json", name)?.toString() ?: throw IOException("Keine Datei")
    }

    private fun write(file: Uri, text: String) =
        (files.openOutputStream(file, "wt") ?: throw IOException("Keine Datei")).use { it.write(text.toByteArray()) }

    private fun nameOf(folder: Uri): String? {
        val document = DocumentsContract.buildDocumentUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder))
        return files.query(document, arrayOf(Document.COLUMN_DISPLAY_NAME), null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }

    private fun release(folder: String) {
        attempt { files.releasePersistableUriPermission(Uri.parse(folder), ACCESS) }
    }

    private fun MutablePreferences.forget() {
        listOf(Files, Trash, Last, Print).forEach(::remove)
        listOf(Failed, FailureSeen).forEach(::remove)
    }

    /** Ordner gelöscht, Speicher voll, Erlaubnis weg: Jede Dateiablage meldet das mit einer anderen Ausnahme. */
    private inline fun <T> attempt(block: () -> T): T? = try {
        block()
    } catch (_: IOException) {
        null
    } catch (_: RuntimeException) {
        null
    }
}

private fun String?.lines(): List<String> = orEmpty().split("\n").filter { it.isNotEmpty() }

private fun String.fingerprint(): String =
    MessageDigest.getInstance("SHA-256").digest(toByteArray()).joinToString("") { "%02x".format(it) }
