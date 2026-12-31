import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.lib(alias: String) = findLibrary(alias).get()

internal fun VersionCatalog.int(alias: String) = findVersion(alias).get().requiredVersion.toInt()

/** Was für jedes Android-Modul gilt, egal ob App oder Bibliothek. */
internal fun Project.configureAndroid(android: CommonExtension) {
    // ":feature:tasks" -> "io.github.justify87.regu.feature.tasks"
    android.namespace = "io.github.justify87.regu" + path.replace(':', '.')
    android.compileSdk {
        version = release(libs.int("compileSdk")) { minorApiLevel = libs.int("compileSdkMinor") }
    }
    android.defaultConfig.minSdk = libs.int("minSdk")
    android.compileOptions.sourceCompatibility = JavaVersion.VERSION_17
    android.compileOptions.targetCompatibility = JavaVersion.VERSION_17
    android.testOptions.unitTests.isIncludeAndroidResources = true
    android.testOptions.unitTests.all {
        it.systemProperty("robolectric.enabledSdks", libs.int("testSdk"))
    }
}
