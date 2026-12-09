package com.altarnik88.calculator.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.altarnik88.calculator.R

val PlexCondensed = FontFamily(
    Font(R.font.plex_condensed_regular, FontWeight.Normal),
    Font(R.font.plex_condensed_medium, FontWeight.Medium),
    Font(R.font.plex_condensed_semibold, FontWeight.SemiBold),
)

// Monospace keeps every character on the same pitch, so the caret and scale ticks line up.
val PlexMono = FontFamily(Font(R.font.plex_mono_regular, FontWeight.Normal))

private val Base = Typography()

val CalculatorTypography = Typography(
    displayLarge = Base.displayLarge.copy(fontFamily = PlexCondensed),
    displayMedium = Base.displayMedium.copy(fontFamily = PlexCondensed),
    displaySmall = Base.displaySmall.copy(fontFamily = PlexCondensed),
    headlineLarge = Base.headlineLarge.copy(fontFamily = PlexCondensed),
    headlineMedium = Base.headlineMedium.copy(fontFamily = PlexCondensed),
    headlineSmall = Base.headlineSmall.copy(fontFamily = PlexCondensed),
    titleLarge = Base.titleLarge.copy(fontFamily = PlexCondensed, fontWeight = FontWeight.SemiBold),
    titleMedium = Base.titleMedium.copy(fontFamily = PlexCondensed, fontWeight = FontWeight.SemiBold),
    titleSmall = Base.titleSmall.copy(fontFamily = PlexCondensed),
    bodyLarge = Base.bodyLarge.copy(fontFamily = PlexCondensed),
    bodyMedium = Base.bodyMedium.copy(fontFamily = PlexCondensed),
    bodySmall = Base.bodySmall.copy(fontFamily = PlexCondensed),
    labelLarge = Base.labelLarge.copy(fontFamily = PlexCondensed, fontWeight = FontWeight.SemiBold),
    labelMedium = Base.labelMedium.copy(fontFamily = PlexCondensed),
    labelSmall = Base.labelSmall.copy(fontFamily = PlexCondensed),
)
