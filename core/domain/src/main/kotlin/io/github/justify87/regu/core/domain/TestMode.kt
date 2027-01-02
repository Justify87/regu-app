package io.github.justify87.regu.core.domain

import kotlinx.coroutines.flow.Flow

/** Beispielaufgaben zum Ausprobieren. Aufgaben und Einstellungen des Nutzers bleiben so lange unberührt und ausgeblendet. */
interface TestMode {
    val on: Flow<Boolean>

    /** Beginnt jedes Mal frisch, mit einer Kopie der Einstellungen ohne Pausen. Übersteht den Neustart. */
    suspend fun turnOn()

    /** Danach ist alles wie vor [turnOn]. */
    suspend fun turnOff()
}
