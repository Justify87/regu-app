plugins {
    id("com.android.application")
    id("dev.zacsweers.metro")
    id("regu.android.compose")
}

android {
    configureAndroid(this)
    defaultConfig.targetSdk = libs.int("targetSdk")
}

dependencies {
    testImplementation(libs.lib("junit"))
    testImplementation(libs.lib("robolectric"))
    testImplementation(libs.lib("androidx-test-core"))
}
