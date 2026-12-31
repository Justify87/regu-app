// Alles, was ein Feature-Modul braucht. Ein neues Feature kommt damit mit einer Zeile aus.
plugins {
    id("regu.android.library")
    id("regu.android.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:designsystem"))
    implementation(libs.lib("androidx-lifecycle-runtime-compose"))
    implementation(libs.lib("androidx-navigation3-runtime"))
    implementation(libs.lib("metrox-viewmodel-compose"))
}
