package io.github.justify87.regu.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak

/** Google Sans Flex (OFL 1.1, siehe LICENSES). Eine Datei, daraus alle Breiten und Stärken. */
@OptIn(ExperimentalTextApi::class)
private fun flex(weight: FontWeight, width: Float) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.width(width),
        FontVariation.Setting("ROND", 100f),
    ),
)

private val TextFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
        .map { flex(it, width = 100f) },
)

/** Für Überschriften: sehr fett und breit. */
private val HeadlineFamily = FontFamily(flex(FontWeight.Black, width = 130f))

private fun TextStyle.headline() = copy(
    fontFamily = HeadlineFamily,
    fontWeight = FontWeight.Black,
    lineBreak = LineBreak.Heading,
    hyphens = Hyphens.Auto,
)

private fun TextStyle.text(weight: FontWeight? = fontWeight) = copy(fontFamily = TextFamily, fontWeight = weight)

internal val ReguTypography = Typography().run {
    copy(
        displayLarge = displayLarge.headline(),
        displayMedium = displayMedium.headline(),
        displaySmall = displaySmall.headline(),
        headlineLarge = headlineLarge.text(FontWeight.Bold), // Kalenderkopf: breit passt das Jahr nicht mehr hinein
        headlineMedium = headlineMedium.headline(),
        headlineSmall = headlineSmall.headline(),
        titleLarge = titleLarge.text(FontWeight.Bold),
        titleMedium = titleMedium.text(FontWeight.Bold),
        titleSmall = titleSmall.text(FontWeight.Bold),
        bodyLarge = bodyLarge.text(FontWeight.Medium),
        bodyMedium = bodyMedium.text(FontWeight.Medium),
        bodySmall = bodySmall.text(),
        labelLarge = labelLarge.text(FontWeight.SemiBold),
        labelMedium = labelMedium.text(),
        labelSmall = labelSmall.text(),
    )
}
