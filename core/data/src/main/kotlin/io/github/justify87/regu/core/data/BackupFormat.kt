package io.github.justify87.regu.core.data

import io.github.justify87.regu.core.domain.BackupContent
import io.github.justify87.regu.core.domain.Recurrence
import io.github.justify87.regu.core.domain.RepeatUnit
import io.github.justify87.regu.core.domain.TaskRecord
import io.github.justify87.regu.core.domain.UserSettings
import java.time.DateTimeException
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Aufbau der Sicherungsdatei. Ändert er sich, [VERSION] erhöhen und alte Versionen weiter lesen:
 * Dateien von heute müssen auch in Jahren noch funktionieren.
 */
internal object BackupFormat {
    private const val FORMAT = "regu-backup"
    private const val VERSION = 4

    fun encode(tasks: List<TaskRecord>, settings: UserSettings): String = JSONObject()
        .put("format", FORMAT)
        .put("version", VERSION)
        .put("settings", SettingsFormat.encode(settings)) // Ältere Versionen lesen darüber hinweg.
        .put(
            "tasks",
            JSONArray(
                tasks.map { task ->
                    JSONObject()
                        .put("title", task.title)
                        .put("repeat", rule(task.rule))
                        .putOpt("category", task.category)
                        .putOpt("note", task.note)
                        .putOpt("dueOn", task.dueOn?.toString())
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
            else -> BackupContent.Tasks(json.getJSONArray("tasks").objects().map(::task), SettingsFormat.decode(json.optJSONObject("settings")))
        }
    } catch (_: JSONException) {
        BackupContent.Unreadable
    } catch (_: DateTimeException) {
        BackupContent.Unreadable
    } catch (_: IllegalArgumentException) {
        BackupContent.Unreadable
    }

    private fun task(json: JSONObject): TaskRecord {
        val days = json.getJSONArray("completedOn")
        val history = List(days.length()) { LocalDate.parse(days.getString(it)) }
        val (rule, dueOn) = if (json.has("repeat")) {
            rule(json.getJSONObject("repeat")) to json.dayOrNull("dueOn")
        } else {
            inDays(json, history).let { it to it.start }
        }
        return TaskRecord(
            title = json.getString("title").trim().also { require(it.isNotEmpty()) },
            rule = rule,
            category = json.textOrNull("category"),
            dueOn = dueOn,
            history = history,
            note = json.textOrNull("note"),
        )
    }

    /** Bis Version 3 stand nur die Zahl der Tage in der Datei. */
    private fun inDays(json: JSONObject, history: List<LocalDate>): Recurrence {
        val days = json.getInt("intervalDays").also { require(it > 0) }
        val dueOn = when {
            json.has("dueOn") -> LocalDate.parse(json.getString("dueOn"))
            // Bis Version 2 zählte der Rhythmus ab der letzten Erledigung, ohne eine galt der erste Termin.
            history.isNotEmpty() -> history.max().plusDays(days.toLong())
            else -> LocalDate.parse(json.getString("firstDue"))
        }
        return Recurrence.ofDays(days, dueOn)
    }

    private fun rule(rule: Recurrence) = JSONObject()
        .put("start", rule.start.toString())
        .put("unit", rule.unit.name)
        .put("every", rule.every)
        .put("weekdays", JSONArray(rule.weekdays.map { it.value }.sorted()))
        .put("monthDays", JSONArray(rule.monthDays.sorted()))
        .putOpt("ordinal", rule.ordinal)
        .put("months", JSONArray(rule.months.map { it.value }.sorted()))
        .putOpt("until", rule.until?.toString())
        .put("counted", rule.counted)

    private fun rule(json: JSONObject) = Recurrence(
        start = LocalDate.parse(json.getString("start")),
        unit = RepeatUnit.valueOf(json.getString("unit")),
        every = json.getInt("every"),
        weekdays = json.numbers("weekdays").map(DayOfWeek::of).toSet(),
        monthDays = json.numbers("monthDays"),
        ordinal = if (json.has("ordinal")) json.getInt("ordinal") else null,
        months = json.numbers("months").map(Month::of).toSet(),
        until = json.dayOrNull("until"),
        counted = json.getBoolean("counted"),
    )

    private fun JSONObject.textOrNull(name: String) =
        if (isNull(name)) null else getString(name).trim().ifEmpty { null }

    private fun JSONObject.dayOrNull(name: String) = if (isNull(name)) null else LocalDate.parse(getString(name))

    private fun JSONObject.numbers(name: String): Set<Int> =
        getJSONArray(name).let { array -> List(array.length(), array::getInt) }.toSet()

    private fun JSONArray.objects() = List(length(), ::getJSONObject)
}
