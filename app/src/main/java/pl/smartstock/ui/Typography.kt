package pl.smartstock.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import pl.smartstock.R

// Jedna czcionka dla wszystkich ekranów aplikacji.
@OptIn(ExperimentalTextApi::class)
val Playfair = FontFamily(
    Font(R.font.playfair_display, weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.playfair_display, weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.playfair_display, weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.playfair_display, weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

private val defaultTypography = Typography()

val SmartStockTypography = Typography(
    displayLarge = defaultTypography.displayLarge.copy(fontFamily = Playfair),
    displayMedium = defaultTypography.displayMedium.copy(fontFamily = Playfair),
    displaySmall = defaultTypography.displaySmall.copy(fontFamily = Playfair),
    headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = Playfair),
    headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = Playfair),
    headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = Playfair),
    titleLarge = defaultTypography.titleLarge.copy(fontFamily = Playfair),
    titleMedium = defaultTypography.titleMedium.copy(fontFamily = Playfair),
    titleSmall = defaultTypography.titleSmall.copy(fontFamily = Playfair),
    bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = Playfair),
    bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = Playfair),
    bodySmall = defaultTypography.bodySmall.copy(fontFamily = Playfair),
    labelLarge = defaultTypography.labelLarge.copy(fontFamily = Playfair),
    labelMedium = defaultTypography.labelMedium.copy(fontFamily = Playfair),
    labelSmall = defaultTypography.labelSmall.copy(fontFamily = Playfair)
)
