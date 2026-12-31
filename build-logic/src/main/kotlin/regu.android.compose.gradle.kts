// Zusatz für Module mit Oberfläche. Wird zusammen mit einem Android-Plugin angewendet.
plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

dependencies {
    "implementation"(platform(libs.lib("androidx-compose-bom")))
    "testImplementation"(platform(libs.lib("androidx-compose-bom")))
    "testImplementation"(libs.lib("androidx-compose-ui-test-junit4"))
    "debugImplementation"(platform(libs.lib("androidx-compose-bom")))
    "debugImplementation"(libs.lib("androidx-compose-ui-test-manifest"))
}
