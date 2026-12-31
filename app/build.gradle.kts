plugins {
    id("regu.android.application")
}

// Kommt aus der CI. Fehlt er, wird mit dem lokalen Debug-Schlüssel signiert.
val devKeystore = providers.environmentVariable("REGU_DEV_KEYSTORE").orNull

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
        // Zum Ausprobieren auf dem Handy: so schnell wie ein Release, aber als eigene App
        // "Regu Dev" mit temporärem Schlüssel (siehe D009). Der Release-Build bleibt unsigniert.
        create("dev") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            signingConfig = signingConfigs.getByName(if (devKeystore != null) "dev" else "debug")
        }
    }

    lint {
        checkDependencies = true
        warningsAsErrors = false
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
