plugins {
    id("regu.android.feature")
}

// Die Lizenztexte werden in "Über Regu" angezeigt.
android { sourceSets.named("main") { assets.directories.add(rootDir.resolve("LICENSES").path) } }

dependencies {
    implementation(libs.androidx.activity.compose) // Dateiauswahl für die Sicherung
}
