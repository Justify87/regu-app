// Misst die App von außen, auf einem echten Handy oder zum Erzeugen des Startprofils im Emulator.
plugins {
    id("com.android.test")
}

android {
    configureAndroid(this)
    namespace = "io.github.justify87.regu.messung" // sonst dieselbe Kennung wie die gemessene App
    defaultConfig.targetSdk = libs.int("targetSdk")
    defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    targetProjectPath = ":app"
    // Eigener Prozess: Die Messung darf die App nicht bremsen und muss sie beenden können.
    experimentalProperties["android.experimental.self-instrumenting"] = true
    buildTypes {
        create("benchmark") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
}

androidComponents {
    beforeVariants { it.enable = it.buildType == "benchmark" }
}

dependencies {
    implementation(libs.lib("androidx-benchmark-macro"))
    implementation(libs.lib("androidx-test-junit"))
    implementation(libs.lib("androidx-test-uiautomator"))
}
