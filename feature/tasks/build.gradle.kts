plugins {
    id("regu.android.feature")
}

// Die Lizenztexte werden in "Über Regu" angezeigt.
android { sourceSets.named("main") { assets.directories.add(rootDir.resolve("LICENSES").path) } }

dependencies {
    implementation(libs.androidx.activity.compose) // Dateiauswahl für die Sicherung
}

// Bilder der Seiten zum Ansehen (`*PicturesTest`). Als Ergebnis gemeldet, damit sie auch aus dem Zwischenspeicher zurückkommen.
tasks.withType<Test>().configureEach { if (name == "testDebugUnitTest") outputs.dir(layout.buildDirectory.dir("bilder")) }
