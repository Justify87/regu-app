package io.github.justify87.regu.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Medium
import androidx.compose.ui.text.font.FontWeight.Companion.Normal

/** Google Sans Flex (OFL 1.1, siehe LICENSES). Überall dieselbe Breite, nur zwei Stärken (D031). */
@OptIn(ExperimentalTextApi::class)
private fun flex(weight: FontWeight) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("ROND", 100f),
    ),
)

private val Family = FontFamily(flex(Normal), flex(Medium))

private fun TextStyle.flex(weight: FontWeight) = copy(fontFamily = Family, fontWeight = weight)

/** Überschriften und Knöpfe etwas kräftiger, alles zum Lesen normal. */
internal val ReguTypography = Typography().run {
    copy(
        displayLarge = displayLarge.flex(Medium),
        displayMedium = displayMedium.flex(Medium),
        displaySmall = displaySmall.flex(Medium),
        headlineLarge = headlineLarge.flex(Medium),
        headlineMedium = headlineMedium.flex(Medium),
        headlineSmall = headlineSmall.flex(Medium),
        titleLarge = titleLarge.flex(Medium),
        titleMedium = titleMedium.flex(Medium),
        titleSmall = titleSmall.flex(Medium),
        bodyLarge = bodyLarge.flex(Normal),
        bodyMedium = bodyMedium.flex(Normal),
        bodySmall = bodySmall.flex(Normal),
        labelLarge = labelLarge.flex(Medium),
        labelMedium = labelMedium.flex(Medium),
        labelSmall = labelSmall.flex(Medium),
    )
}
