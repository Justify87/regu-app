plugins {
    id("regu.android.application")
}

// Kommt aus der CI. Fehlt er, wird mit dem lokalen Debug-Schlüssel signiert.
val devKeystore = providers.environmentVariable("REGU_DEV_KEYSTORE").orNull

val shrink = providers.gradleProperty("regu.shrink").orNull != "false"

android {
    namespace = "io.github.justify87.regu"

    defaultConfig {
        applicationId = "io.github.justify87.regu"
        versionCode = providers.environmentVariable("REGU_VERSION_CODE").orNull?.toInt() ?: 1
        versionName = "0.1.0"
    }

    signingConfigs {
        if (devKeystore != null) {
            create("dev") {
                storeFile = file(devKeystore)
                storePassword = "regu-dev"
                keyAlias = "regu-dev"
                keyPassword = "regu-dev"
            }
        }
    }

    buildTypes {
        // R8 verkleinert und beschleunigt. Nur zum Aufzeichnen des Startprofils aus (scripts/startprofil.sh),
        // denn das Profil braucht die ursprünglichen Namen.
        release {
            isMinifyEnabled = shrink
            isShrinkResources = shrink
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
        // Zum Ausprobieren auf dem Handy: so schnell wie ein Release, aber als eigene App
        // "Regu Dev" mit temporärem Schlüssel (siehe D009). Der Release-Build bleibt unsigniert.
        create("dev") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            signingConfig = signingConfigs.getByName(if (devKeystore != null) "dev" else "debug")
        }
        // Zum schnellen Ausprobieren direkt vom PC (scripts/probe.sh, D061): immer mit dem lokalen Schlüssel,
        // deshalb eine eigene App neben "Regu Dev". Ihre Daten dürfen jederzeit gelöscht werden.
        create("probe") {
            initWith(getByName("dev"))
            matchingFallbacks += "release"
            applicationIdSuffix = ".probe"
            versionNameSuffix = "-probe"
            signingConfig = signingConfigs.getByName("debug")
        }
        // Zum Messen (Modul :benchmark): wie "Regu Dev", aber mit eigener Kennung und Testaufgaben.
        create("benchmark") {
            initWith(getByName("dev"))
            matchingFallbacks += "release"
            applicationIdSuffix = ".benchmark"
            versionNameSuffix = "-messung"
            signingConfig = signingConfigs.getByName("debug")
            isProfileable = true
        }
    }

    lint {
        checkDependencies = true
        warningsAsErrors = false
        // Die Kurzprüfung bei jedem APK-Bau wiederholt nur einen Teil von lintDebug und kostet bis zu 30 s (M18).
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:domain"))
    implementation(project(":feature:tasks"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.metrox.android)
    implementation(libs.metrox.viewmodel.compose)
}
