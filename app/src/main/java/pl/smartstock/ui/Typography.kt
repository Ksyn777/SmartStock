package pl.smartstock.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

private fun TextStyle.systemStyle() = copy(
    fontFamily = FontFamily.SansSerif,
    fontFeatureSettings = "tnum"
)

private val defaults = Typography()

val SmartStockTypography = Typography(
    displayLarge = defaults.displayLarge.systemStyle(),
    displayMedium = defaults.displayMedium.systemStyle(),
    displaySmall = defaults.displaySmall.systemStyle(),
    headlineLarge = defaults.headlineLarge.systemStyle(),
    headlineMedium = defaults.headlineMedium.systemStyle(),
    headlineSmall = defaults.headlineSmall.systemStyle(),
    titleLarge = defaults.titleLarge.systemStyle(),
    titleMedium = defaults.titleMedium.systemStyle(),
    titleSmall = defaults.titleSmall.systemStyle(),
    bodyLarge = defaults.bodyLarge.systemStyle(),
    bodyMedium = defaults.bodyMedium.systemStyle(),
    bodySmall = defaults.bodySmall.systemStyle(),
    labelLarge = defaults.labelLarge.systemStyle(),
    labelMedium = defaults.labelMedium.systemStyle(),
    labelSmall = defaults.labelSmall.systemStyle()
)
