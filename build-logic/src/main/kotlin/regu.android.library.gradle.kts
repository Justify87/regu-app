plugins {
    id("com.android.library")
    id("dev.zacsweers.metro")
}

android {
    configureAndroid(this)
}

dependencies {
    testImplementation(libs.lib("junit"))
    testImplementation(libs.lib("robolectric"))
    testImplementation(libs.lib("androidx-test-core"))
    testImplementation(libs.lib("kotlinx-coroutines-test"))
}
