plugins {
    id("regu.android.library")
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

// Der Aufbau jeder Datenbankversion wird eingecheckt. So lassen sich Umbauten später testen.
room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    api(project(":core:domain"))
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room3.runtime)
    implementation(libs.androidx.sqlite.framework)
    implementation(libs.kotlinx.coroutines.android)
    ksp(libs.androidx.room3.compiler)
}
