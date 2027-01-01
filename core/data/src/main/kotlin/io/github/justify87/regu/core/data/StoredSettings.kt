package io.github.justify87.regu.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.justify87.regu.core.domain.AppColor
import io.github.justify87.regu.core.domain.Brightness
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.core.domain.UserSettings.Companion.DAYS_AHEAD
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val DaysAhead = intPreferencesKey("daysAhead")
private val ShowDone = booleanPreferencesKey("showDone")
private val BrightnessName = stringPreferencesKey("brightness")
private val ColorName = stringPreferencesKey("color")
private val ReadNames = booleanPreferencesKey("readNames")

private val Default = UserSettings()

internal class StoredSettings(private val store: DataStore<Preferences>) : Settings {
    override val current: Flow<UserSettings> = store.data.map { it.toSettings() }.distinctUntilChanged()

    override suspend fun change(change: (UserSettings) -> UserSettings) {
        store.edit {
            val new = change(it.toSettings())
            it[DaysAhead] = new.daysAhead.coerceIn(DAYS_AHEAD)
            it[ShowDone] = new.showDone
            it[BrightnessName] = new.brightness.name
            it[ColorName] = new.color.name
            it[ReadNames] = new.readNames
            it.store(new.taskColors)
        }
    }
}

/** Was fehlt oder aus einer neueren Version stammt, bekommt die Voreinstellung. */
private fun Preferences.toSettings() = UserSettings(
    daysAhead = (this[DaysAhead] ?: Default.daysAhead).coerceIn(DAYS_AHEAD),
    showDone = this[ShowDone] ?: Default.showDone,
    brightness = Brightness.entries.find { it.name == this[BrightnessName] } ?: Default.brightness,
    color = AppColor.entries.find { it.name == this[ColorName] } ?: Default.color,
    readNames = this[ReadNames] ?: Default.readNames,
    taskColors = toColors(),
)
