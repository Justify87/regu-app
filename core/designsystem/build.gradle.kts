plugins {
    id("regu.android.library")
    id("regu.android.compose")
}

dependencies {
    api(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation3.ui) // für den Übergang zwischen Bildschirmen
}
