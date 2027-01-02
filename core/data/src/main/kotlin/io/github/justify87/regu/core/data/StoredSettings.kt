package io.github.justify87.regu.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.justify87.regu.core.domain.AppColor
import io.github.justify87.regu.core.domain.Brightness
import io.github.justify87.regu.core.domain.IconStyle
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.core.domain.UserSettings
import io.github.justify87.regu.core.domain.UserSettings.Companion.DAYS_AHEAD
import io.github.justify87.regu.core.domain.UserSettings.Companion.DAY_STARTS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val DaysAhead = intPreferencesKey("daysAhead")
private val ShowDone = booleanPreferencesKey("showDone")
private val BrightnessName = stringPreferencesKey("brightness")
private val ColorName = stringPreferencesKey("color")
private val ReadNames = booleanPreferencesKey("readNames")
private val Pauses = stringPreferencesKey("pauses")
private val DayStartsAt = intPreferencesKey("dayStartsAt")
private val IconStyleName = stringPreferencesKey("iconStyle")

private val Default = UserSettings()

internal class StoredSettings(val store: DataStore<Preferences>) : Settings {
    override val current: Flow<UserSettings> = store.data.map { it.toSettings() }.distinctUntilChanged()

    override suspend fun change(change: (UserSettings) -> UserSettings) {
        store.edit { it.store(change(it.toSettings())) }
    }
}

internal fun MutablePreferences.store(new: UserSettings) {
    this[DaysAhead] = new.daysAhead.coerceIn(DAYS_AHEAD)
    this[ShowDone] = new.showDone
    this[BrightnessName] = new.brightness.name
    this[ColorName] = new.color.name
    this[ReadNames] = new.readNames
    store(new.taskColors)
    this[Pauses] = new.pauses.asText()
    this[DayStartsAt] = new.dayStartsAt.coerceIn(DAY_STARTS)
    this[IconStyleName] = new.iconStyle.name
}

/** Was fehlt oder aus einer neueren Version stammt, bekommt die Voreinstellung. */
internal fun Preferences.toSettings() = UserSettings(
    daysAhead = (this[DaysAhead] ?: Default.daysAhead).coerceIn(DAYS_AHEAD),
    showDone = this[ShowDone] ?: Default.showDone,
    brightness = Brightness.entries.find { it.name == this[BrightnessName] } ?: Default.brightness,
    color = AppColor.entries.find { it.name == this[ColorName] } ?: Default.color,
    readNames = this[ReadNames] ?: Default.readNames,
    taskColors = toColors(),
    pauses = this[Pauses]?.toPauses() ?: Default.pauses,
    dayStartsAt = (this[DayStartsAt] ?: Default.dayStartsAt).coerceIn(DAY_STARTS),
    iconStyle = IconStyle.entries.find { it.name == this[IconStyleName] } ?: Default.iconStyle,
)
