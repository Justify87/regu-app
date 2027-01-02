package io.github.justify87.regu

import android.app.Activity
import android.app.UiModeManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.android.ActivityKey
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory
import io.github.justify87.regu.core.designsystem.ReguTheme
import io.github.justify87.regu.core.domain.AutoBackup
import io.github.justify87.regu.core.domain.Brightness
import io.github.justify87.regu.core.domain.Settings
import io.github.justify87.regu.feature.tasks.settings.tint

@Inject
@ActivityKey
@ContributesIntoMap(AppScope::class, binding<Activity>())
class MainActivity(
    private val viewModelFactory: MetroViewModelFactory,
    private val settings: Settings,
    private val autoBackup: AutoBackup,
) : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) autoBackup.saveIfChanged() // falls es beim letzten Mal nicht mehr gereicht hat
        setContent {
            // Hell und dunkel wechseln ohne Neustart der Seite. Die Symbole der Statusleiste brauchen dafür einen Anstoß.
            val dark = isSystemInDarkTheme()
            LaunchedEffect(dark) { enableEdgeToEdge() }
            val current by settings.current.collectAsState(null)
            // Erst mit den Einstellungen zeichnen, sonst blitzt beim Start die falsche Farbe auf.
            current?.let { now ->
                LaunchedEffect(now.brightness) { apply(now.brightness) }
                CompositionLocalProvider(LocalMetroViewModelFactory provides viewModelFactory) {
                    ReguTheme(dark, tint = now.color.tint) { ReguNavigation() }
                }
            }
        }
    }

    /** Nicht erst in `onStop`: Wer die App gleich wegwischt, beendet sie vorher. */
    override fun onPause() {
        super.onPause()
        if (!isChangingConfigurations) autoBackup.saveIfChanged()
    }

    /** Android merkt sich das für die App, auch für den Startbildschirm. */
    private fun apply(brightness: Brightness) = getSystemService(UiModeManager::class.java).setApplicationNightMode(
        when (brightness) {
            Brightness.PHONE -> UiModeManager.MODE_NIGHT_AUTO
            Brightness.LIGHT -> UiModeManager.MODE_NIGHT_NO
            Brightness.DARK -> UiModeManager.MODE_NIGHT_YES
        },
    )
}
