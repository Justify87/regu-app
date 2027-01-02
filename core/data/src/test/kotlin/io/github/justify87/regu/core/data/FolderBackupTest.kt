package io.github.justify87.regu.core.data

import android.Manifest
import android.content.Context
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.database.MatrixCursor
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.DocumentsProvider
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import io.github.justify87.regu.core.domain.AutoBackupState
import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.Today
import java.io.File
import java.io.FileNotFoundException
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

private const val AUTHORITY = "regu.test.documents"

@RunWith(RobolectricTestRunner::class)
class FolderBackupTest {
    @get:Rule val temporary = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val database = ReguDatabase.open(context)
    private val settings = KeptSettings()
    private var day = LocalDate.of(2027, 1, 2)
    private val root by lazy { temporary.newFolder("Regu") }
    private val folder = DocumentsContract.buildTreeDocumentUri(AUTHORITY, "root").toString()

    @Before
    fun offerFolder() {
        FolderProvider.root = root
        FolderProvider.full = false
        Robolectric.buildContentProvider(FolderProvider::class.java).create(
            ProviderInfo().apply {
                authority = AUTHORITY
                exported = true
                grantUriPermissions = true
                readPermission = Manifest.permission.MANAGE_DOCUMENTS
                writePermission = Manifest.permission.MANAGE_DOCUMENTS
            },
        )
    }

    @After fun close() = database.close()

    private fun TestScope.backup() = FolderBackup(
        dao = database.taskDao(),
        settings = settings,
        store = PreferenceDataStoreFactory.create(scope = backgroundScope) { File(temporary.root, "settings.preferences_pb") },
        today = Today { flowOf(day) },
        files = context.contentResolver,
        scope = this,
    )

    private suspend fun addTask(title: String) = database.taskDao().insertRecord(record(title, 7, day))

    /** Wie das Verlassen der App, gewartet bis alles geschrieben ist. */
    private suspend fun TestScope.leave(backup: FolderBackup) {
        backup.saveIfChanged()
        coroutineContext.job.children.forEach { if (it != backgroundScope.coroutineContext.job) it.join() }
    }

    private fun names() = root.list().orEmpty().sorted()

    private fun days() = names().map { it.removePrefix("regu-auto-").take(10) }

    private fun titles(name: String) = (BackupFormat.decode(File(root, name).readText()) as BackupContent.Tasks).tasks.map { it.title }

    @Test
    fun `sichert sofort und danach nur nach einer Aenderung, eine Datei am Tag`() = runTest {
        val backup = backup()
        addTask("Bad putzen")
        assertTrue(backup.use(folder))
        assertEquals(listOf("regu-auto-2027-01-02.json"), names())
        assertEquals(AutoBackupState("Regu", day), backup.state.first())

        addTask("Müll")
        leave(backup)
        assertEquals(listOf("Bad putzen", "Müll"), titles(names().single()))

        day = day.plusDays(1)
        leave(backup)
        assertEquals(1, names().size)

        settings.change { it.copy(daysAhead = 9) }
        leave(backup)
        assertEquals(listOf("2027-01-02", "2027-01-03"), days())
    }

    @Test
    fun `die sechste Datei verdraengt die aelteste, fremde Dateien bleiben`() = runTest {
        File(root, "regu-auto-2026-01-01.json").writeText("von früher")
        val backup = backup()
        addTask("0")
        backup.use(folder)
        for (number in 1..6) {
            day = day.plusDays(1)
            addTask("$number")
            leave(backup)
        }

        assertEquals(listOf("2026-01-01") + (4..8).map { "2027-01-0$it" }, days())
    }

    @Test
    fun `eine vorhandene Datei vom selben Tag wird nach einer Neuinstallation nicht ueberschrieben`() = runTest {
        File(root, "regu-auto-2027-01-02.json").writeText("gute Sicherung")
        addTask("Erste Aufgabe")
        backup().use(folder)

        assertEquals("gute Sicherung", File(root, "regu-auto-2027-01-02.json").readText())
        assertEquals(2, names().size)
    }

    @Test
    fun `eine leere App sichert nicht`() = runTest {
        val backup = backup()
        backup.use(folder)
        leave(backup)

        assertEquals(emptyList<String>(), names())
        assertEquals(AutoBackupState("Regu"), backup.state.first())
    }

    @Test
    fun `ein fehlender Ordner wird gemeldet, einmal gesehen bleibt gesehen, und danach geht es weiter`() = runTest {
        val backup = backup()
        addTask("Bad putzen")
        backup.use(folder)
        val started = day
        day = day.plusDays(1)
        root.deleteRecursively()

        addTask("Müll")
        leave(backup)
        assertEquals(AutoBackupState("Regu", started, failed = true), backup.state.first())
        backup.failureSeen()
        leave(backup)
        assertEquals(AutoBackupState("Regu", started, failed = true, failureSeen = true), backup.state.first())

        root.mkdir()
        leave(backup)
        assertEquals(listOf("Bad putzen", "Müll"), titles("regu-auto-2027-01-03.json"))
        assertEquals(false, backup.state.first().failed)
    }

    @Test
    fun `bricht das Schreiben ab, bleibt die gute Datei von heute und die halbe verschwindet`() = runTest {
        val backup = backup()
        addTask("Bad putzen")
        backup.use(folder)
        FolderProvider.full = true
        addTask("Müll")
        leave(backup)
        assertEquals(listOf("Bad putzen"), titles(names().single()))
        assertTrue(backup.state.first().failed)

        FolderProvider.full = false
        leave(backup)
        assertEquals(listOf("Bad putzen", "Müll"), titles(names().single()))
    }

    @Test
    fun `leere Reste vom Abbruch verschwinden, Fremdes und Volles bleibt`() = runTest {
        File(root, "regu-auto-2027-01-01.json").createNewFile()
        File(root, "regu-auto-2026-12-31.json").writeText("voll")
        File(root, "Einkauf.txt").createNewFile()
        addTask("Bad putzen")
        backup().use(folder)

        assertEquals(listOf("Einkauf.txt", "regu-auto-2026-12-31.json", "regu-auto-2027-01-02.json"), names())
    }

    @Test
    fun `eine geloeschte Datei von heute entsteht neu`() = runTest {
        val backup = backup()
        addTask("Bad putzen")
        backup.use(folder)
        File(root, names().single()).delete()
        addTask("Müll")
        leave(backup)

        assertEquals(listOf("Bad putzen", "Müll"), titles(names().single()))
    }

    @Test
    fun `nach dem Ausschalten bleiben die Dateien, es kommen keine neuen`() = runTest {
        val backup = backup()
        addTask("Bad putzen")
        backup.use(folder)
        backup.stop()
        addTask("Müll")
        leave(backup)

        assertEquals(AutoBackupState(), backup.state.first())
        assertEquals(listOf("Bad putzen"), titles(names().single()))
    }
}

/** Ein Ordner, wie ihn eine Dateiablage auf dem Handy anbietet. */
internal class FolderProvider : DocumentsProvider() {
    override fun onCreate() = true

    private fun file(id: String) = if (id == "root") root else File(root, id)

    private fun existing(id: String) = file(id).also { if (!it.exists()) throw FileNotFoundException(id) }

    override fun isChildDocument(parent: String, document: String) = file(document).exists()

    override fun queryRoots(projection: Array<String>?): Cursor = MatrixCursor(arrayOf())

    override fun queryDocument(id: String, projection: Array<String>?): Cursor =
        MatrixCursor(arrayOf(Document.COLUMN_DISPLAY_NAME)).apply { addRow(arrayOf(existing(id).name)) }

    override fun queryChildDocuments(parent: String, projection: Array<String>?, order: String?): Cursor =
        MatrixCursor(arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_SIZE)).apply {
            existing(parent).listFiles().orEmpty().forEach { addRow(arrayOf(it.name, it.name, it.length())) }
        }

    override fun createDocument(parent: String, type: String, name: String): String {
        existing(parent)
        val free = generateSequence(0) { it + 1 }.map { if (it == 0) name else name.replace(".json", " ($it).json") }.first { !File(root, it).exists() }
        File(root, free).createNewFile()
        return free
    }

    override fun deleteDocument(id: String) {
        existing(id).delete()
    }

    override fun openDocument(id: String, mode: String, signal: CancellationSignal?): ParcelFileDescriptor =
        if (full) throw FileNotFoundException("voll") else ParcelFileDescriptor.open(existing(id), ParcelFileDescriptor.parseMode(mode))

    companion object {
        lateinit var root: File

        /** Anlegen geht noch, schreiben nicht mehr. */
        var full = false
    }
}
