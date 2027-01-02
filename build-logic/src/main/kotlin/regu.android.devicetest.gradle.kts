// Bedient die fertige, verkleinerte App im Emulator von außen wie ein Nutzer (scripts/geraetetest.sh).
plugins {
    id("com.android.test")
}

android {
    configureAndroid(this)
    defaultConfig.targetSdk = libs.int("targetSdk")
    defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    targetProjectPath = ":app"
    // Eigener Prozess: Der Test muss die App beenden, leeren und neu installieren können.
    experimentalProperties["android.experimental.self-instrumenting"] = true
    buildTypes {
        create("dev") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
}

androidComponents {
    beforeVariants { it.enable = it.buildType == "dev" }
}

dependencies {
    implementation(libs.lib("androidx-test-junit"))
    implementation(libs.lib("androidx-test-runner"))
    implementation(libs.lib("androidx-test-uiautomator"))
}
