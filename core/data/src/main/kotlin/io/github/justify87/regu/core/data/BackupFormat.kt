package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.TaskRecord
import java.time.LocalDate
import java.time.format.DateTimeParseException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Aufbau der Sicherungsdatei. Ändert er sich, [VERSION] erhöhen und alte Versionen weiter lesen:
 * Dateien von heute müssen auch in Jahren noch funktionieren.
 */
internal object BackupFormat {
    private const val FORMAT = "regu-backup"
    private const val VERSION = 2

    fun encode(tasks: List<TaskRecord>): String = JSONObject()
        .put("format", FORMAT)
        .put("version", VERSION)
        .put(
            "tasks",
            JSONArray(
                tasks.map { task ->
                    JSONObject()
                        .put("title", task.title)
                        .put("intervalDays", task.intervalDays)
                        .putOpt("category", task.category)
                        .put("firstDue", task.firstDue.toString())
                        .put("completedOn", JSONArray(task.history.map(LocalDate::toString)))
                },
            ),
        )
        .toString(2)

    /** Eine einzige fehlerhafte Aufgabe macht die Datei ungültig. Still etwas wegzulassen wäre schlimmer. */
    fun decode(text: String): BackupContent = try {
        val json = JSONObject(text)
        when {
            json.optString("format") != FORMAT -> BackupContent.Unreadable
            json.getInt("version") > VERSION -> BackupContent.TooNew
            else -> BackupContent.Tasks(json.getJSONArray("tasks").objects().map(::task))
        }
    } catch (_: JSONException) {
        BackupContent.Unreadable
    } catch (_: DateTimeParseException) {
        BackupContent.Unreadable
    } catch (_: IllegalArgumentException) {
        BackupContent.Unreadable
    }

    private fun task(json: JSONObject): TaskRecord {
        val days = json.getJSONArray("completedOn")
        val history = List(days.length()) { LocalDate.parse(days.getString(it)) }
        return TaskRecord(
            title = json.getString("title").trim().also { require(it.isNotEmpty()) },
            intervalDays = json.getInt("intervalDays").also { require(it > 0) },
            category = if (json.isNull("category")) null else json.getString("category").trim().ifEmpty { null },
            // Version 1 kannte keinen ersten Termin, hatte dafür immer einen Verlauf.
            firstDue = if (json.has("firstDue")) LocalDate.parse(json.getString("firstDue")) else requireNotNull(history.minOrNull()),
            history = history,
        )
    }

    private fun JSONArray.objects() = List(length(), ::getJSONObject)
}
