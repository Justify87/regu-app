package io.github.justify87.regu.feature.tasks.settings

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.justify87.regu.feature.tasks.BarIcon
import io.github.justify87.regu.feature.tasks.PageTitle
import io.github.justify87.regu.feature.tasks.PaperPage
import io.github.justify87.regu.feature.tasks.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.github.justify87.regu.core.designsystem.R as DesignR

/** Fremde Teile in der App. Die Texte kommen aus dem Ordner `LICENSES`. */
enum class License(internal val file: String, internal val title: String, @StringRes internal val covers: Int) {
    APACHE("Apache-2.0.txt", "Apache License 2.0", R.string.tasks_license_apache),
    PROTOBUF("BSD-3-Clause-Protobuf.txt", "BSD 3-Clause", R.string.tasks_license_protobuf),
    FONT("OFL-1.1-GoogleSansFlex.txt", "SIL Open Font License 1.1", R.string.tasks_license_font),
    ICONS_MATERIAL("Apache-2.0.txt", "Apache License 2.0", R.string.tasks_license_icons_material),
    ICONS_PHOSPHOR("MIT-Phosphor.txt", "MIT License", R.string.tasks_license_icons_phosphor),
    ICONS_WITH("MIT-with-icons.txt", "MIT License", R.string.tasks_license_icons_with),
}

@Composable
internal fun AboutRoute(onLicense: (License) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    AboutScreen(remember { context.version() }, onLicense, onBack)
}

private fun Context.version(): String = with(packageManager.getPackageInfo(packageName, 0)) { "$versionName ($longVersionCode)" }

@Composable
internal fun AboutScreen(version: String, onLicense: (License) -> Unit, onBack: () -> Unit) {
    val title = stringResource(R.string.tasks_about)
    PaperPage(
        name = title,
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onBack) },
        title = { PageTitle(title) },
        scroll = rememberScrollState(),
    ) {
        Group {
            Line(DesignR.drawable.ic_info, stringResource(R.string.tasks_about_version), version)
            Line(DesignR.drawable.ic_lock, stringResource(R.string.tasks_about_data), stringResource(R.string.tasks_about_data_explain))
        }
        Group(stringResource(R.string.tasks_about_licenses)) {
            License.entries.forEach { SettingLine(DesignR.drawable.ic_note, stringResource(it.covers), it.title) { onLicense(it) } }
        }
    }
}

@Composable
internal fun LicenseScreen(license: License, onBack: () -> Unit) {
    val assets = LocalContext.current.assets
    val paragraphs by produceState(emptyList<String>(), license) {
        value = withContext(Dispatchers.IO) { assets.open(license.file).bufferedReader().use { it.readText() } }.paragraphs()
    }
    PaperPage(
        name = license.title,
        bar = { BarIcon(DesignR.drawable.ic_back, stringResource(R.string.tasks_back), onBack) },
        title = { PageTitle(license.title) },
        scroll = rememberScrollState(),
    ) {
        paragraphs.forEach {
            Text(it, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
        }
    }
}

/** Die Dateien brechen Zeilen fest um. Auf dem Handy bricht der Text selbst um. */
private fun String.paragraphs() =
    replace(Regex("-{5,}"), "").split(Regex("""\R\s*\R""")).map { part -> part.lines().joinToString(" ") { it.trim() }.trim() }.filter { it.isNotEmpty() }
