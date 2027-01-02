package io.github.justify87.regu.core.data

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.justify87.regu.core.domain.UserSettings
import org.json.JSONObject

/** In der Sicherung stehen die Einstellungen unter denselben Namen wie im Speicher der App. */
internal object SettingsFormat {
    fun encode(settings: UserSettings): JSONObject {
        val stored = mutablePreferencesOf().apply { store(settings) }.asMap().mapKeys { it.key.name }
        return JSONObject(stored.toSortedMap() as Map<*, *>)
    }

    /** Unlesbare Einstellungen sollen das Einspielen der Aufgaben nicht verhindern. */
    fun decode(json: JSONObject?): UserSettings? = try {
        json?.let {
            val stored = mutablePreferencesOf()
            for (name in it.keys()) when (val value = it.get(name)) {
                is Boolean -> stored[booleanPreferencesKey(name)] = value
                is Int -> stored[intPreferencesKey(name)] = value
                is String -> stored[stringPreferencesKey(name)] = value
            }
            stored.toSettings()
        }
    } catch (_: ClassCastException) {
        null
    }
}
