package com.altarnik88.calculator.ui.theme

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import android.view.Window
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.altarnik88.calculator.data.ThemeMode

private val DarkColors = darkColorScheme(
    primary = Signal,
    onPrimary = InkNight,
    primaryContainer = InkPanel,
    onPrimaryContainer = Signal,
    secondary = Coral,
    onSecondary = InkNight,
    background = InkNight,
    onBackground = Ivory,
    surface = InkNight,
    onSurface = Ivory,
    surfaceDim = InkNight,
    surfaceBright = InkRaised,
    surfaceContainerLowest = InkNight,
    surfaceContainerLow = InkPanel,
    surfaceContainer = InkPanel,
    surfaceContainerHigh = InkKey,
    surfaceContainerHighest = InkRaised,
    surfaceVariant = InkPanel,
    onSurfaceVariant = Mist,
    outline = Color(0xFF3A4B6A),
    outlineVariant = Color(0xFF26344D),
    inverseSurface = Ivory,
    inverseOnSurface = InkNight,
    inversePrimary = Rust,
    error = ErrorDark,
    onError = InkNight,
    scrim = Scrim,
)

private val LightColors = lightColorScheme(
    primary = Rust,
    onPrimary = Color.White,
    primaryContainer = PaperPanel,
    onPrimaryContainer = Rust,
    secondary = CoralDeep,
    onSecondary = Color.White,
    background = Paper,
    onBackground = InkText,
    surface = Paper,
    onSurface = InkText,
    surfaceDim = PaperPanel,
    surfaceBright = PaperKey,
    surfaceContainerLowest = PaperKey,
    surfaceContainerLow = PaperPanel,
    surfaceContainer = PaperPanel,
    surfaceContainerHigh = PaperKey,
    surfaceContainerHighest = PaperRaised,
    surfaceVariant = PaperPanel,
    onSurfaceVariant = Slate,
    outline = Color(0xFFC9BFAA),
    outlineVariant = Color(0xFFE0D7C6),
    inverseSurface = InkText,
    inverseOnSurface = Paper,
    inversePrimary = SignalLight,
    error = ErrorLight,
    onError = Color.White,
    scrim = Scrim,
)

fun stageColor(dark: Boolean): Color = if (dark) InkNight else Paper

@Composable
fun CalculatorTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val scheme = if (dark) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            applySystemBarAppearance(window = activity.window, view = view, dark = dark)
        }
    }
    CompositionLocalProvider(LocalCalcPalette provides if (dark) DarkPalette else LightPalette) {
        MaterialTheme(colorScheme = scheme, typography = CalculatorTypography) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(scheme.background),
            ) {
                content()
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun applySystemBarAppearance(window: Window, view: View, dark: Boolean) {
    val color = stageColor(dark).toArgb()
    window.statusBarColor = color
    window.navigationBarColor = color
    window.setBackgroundDrawable(ColorDrawable(color))
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.isStatusBarContrastEnforced = false
        window.isNavigationBarContrastEnforced = false
    }
    WindowCompat.getInsetsController(window, view).apply {
        isAppearanceLightStatusBars = !dark
        isAppearanceLightNavigationBars = !dark
    }
}
