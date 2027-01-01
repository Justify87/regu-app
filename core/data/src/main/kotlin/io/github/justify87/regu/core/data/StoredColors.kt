package io.github.justify87.regu.core.data

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.core.domain.Gradient
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Shade
import io.github.justify87.regu.core.domain.Stop
import io.github.justify87.regu.core.domain.Strength
import io.github.justify87.regu.core.domain.TaskColors
import io.github.justify87.regu.core.domain.TaskColors.Companion.LAST_AFTER

private val PaletteName = stringPreferencesKey("palette")
private val Own = stringPreferencesKey("ownColors")
private val LastAfter = intPreferencesKey("lastColorAfter")
private val FixedDays = booleanPreferencesKey("fixedDays")
private val Place = stringPreferencesKey("colorPlace")
private val StrengthName = stringPreferencesKey("colorStrength")
private val InSteps = booleanPreferencesKey("colorSteps")
private val Done = stringPreferencesKey("doneColor")

private val Default = TaskColors()
private const val NONE = "-"

internal fun MutablePreferences.store(colors: TaskColors) {
    this[PaletteName] = colors.palette.name
    colors.own.let { if (it == null) remove(Own) else this[Own] = it.asText() }
    this[LastAfter] = colors.lastAfter.coerceIn(LAST_AFTER)
    this[FixedDays] = colors.fixedDays
    this[Place] = colors.place.name
    this[StrengthName] = colors.strength.name
    this[InSteps] = colors.inSteps
    this[Done] = colors.done.asText()
}

/** Was fehlt oder nicht lesbar ist, bekommt die Voreinstellung. */
internal fun Preferences.toColors(): TaskColors {
    val own = this[Own]?.toGradient()
    return TaskColors(
        palette = Palette.entries.find { it.name == this[PaletteName] }?.takeIf { it != Palette.OWN || own != null } ?: Default.palette,
        own = own,
        lastAfter = (this[LastAfter] ?: Default.lastAfter).coerceIn(LAST_AFTER),
        fixedDays = this[FixedDays] ?: Default.fixedDays,
        place = ColorPlace.entries.find { it.name == this[Place] } ?: Default.place,
        strength = Strength.entries.find { it.name == this[StrengthName] } ?: Default.strength,
        inSteps = this[InSteps] ?: Default.inSteps,
        done = this[Done]?.toShade(),
    )
}

/** Erst die Farbe für "Noch nicht dran", dann jede weitere mit ihrer Lage davor: `-|0.0:0.89,0.15,91.0|1.0:0.7,0.17,27.0`. */
private fun Gradient.asText() = (listOf(upcoming.asText()) + stops.map { "${it.at}:${it.shade.asText()}" }).joinToString("|")

private fun Shade?.asText() = if (this == null) NONE else "$light,$chroma,$hue"

private fun String.toShade(): Shade? {
    val parts = split(",").map { it.toFloatOrNull()?.takeIf(Float::isFinite) ?: return null }
    return if (parts.size == 3) Shade(parts[0].coerceIn(0f, 1f), parts[1].coerceIn(0f, 0.4f), parts[2]) else null
}

private fun String.toGradient(): Gradient? {
    val parts = split("|")
    val stops = parts.drop(1).map { stop ->
        val at = stop.substringBefore(":").toFloatOrNull()?.takeIf { it in 0f..1f } ?: return null
        Stop(at, stop.substringAfter(":").toShade())
    }
    return if (stops.size in Gradient.STOPS) Gradient(parts.first().toShade(), stops) else null
}
