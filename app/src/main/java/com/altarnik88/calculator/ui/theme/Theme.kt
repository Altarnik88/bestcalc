package com.altarnik88.calculator.ui.theme

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import android.view.Window
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.altarnik88.calculator.data.ThemeMode

private val DarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = OnAccent,
    background = StageDark,
    onBackground = TextPrimaryDark,
    surface = CardDark,
    onSurface = TextPrimaryDark,
    surfaceDim = StageDark,
    surfaceBright = KeyDark,
    surfaceContainer = CardDark,
    surfaceContainerHigh = WellDark,
    surfaceContainerHighest = KeyDark,
    surfaceVariant = WellDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorRed,
    onError = Color.White,
    scrim = Scrim,
)

private val LightColors = lightColorScheme(
    primary = Accent,
    onPrimary = OnAccent,
    background = StageLight,
    onBackground = TextPrimaryLight,
    surface = CardLight,
    onSurface = TextPrimaryLight,
    surfaceDim = CardLight,
    surfaceBright = KeyLight,
    surfaceContainer = CardLight,
    surfaceContainerHigh = WellLight,
    surfaceContainerHighest = KeyLight,
    surfaceVariant = WellLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
    error = ErrorRedLight,
    onError = Color.White,
    scrim = Scrim,
)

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
    val target = if (dark) DarkColors else LightColors
    val duration = motionMillis(Motion.overlay)
    val scheme = animateScheme(target, duration)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            applySystemBarAppearance(
                window = (view.context as Activity).window,
                view = view,
                dark = dark,
            )
        }
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = CalculatorTypography,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(scheme.background),
        ) {
            content()
        }
    }
}

@Suppress("DEPRECATION")
private fun applySystemBarAppearance(window: Window, view: View, dark: Boolean) {
    val color = (if (dark) StageDark else StageLight).toArgb()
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

@Composable
private fun animateScheme(target: ColorScheme, duration: Int): ColorScheme {
    val spec = tween<Color>(durationMillis = duration, easing = Motion.emphasizedDecelerate)
    return target.copy(
        background = animateColorAsState(target.background, spec, label = "bg").value,
        surface = animateColorAsState(target.surface, spec, label = "surface").value,
        surfaceContainer = animateColorAsState(target.surfaceContainer, spec, label = "sc").value,
        surfaceContainerHigh = animateColorAsState(target.surfaceContainerHigh, spec, label = "sch").value,
        surfaceContainerHighest = animateColorAsState(target.surfaceContainerHighest, spec, label = "schh").value,
        onBackground = animateColorAsState(target.onBackground, spec, label = "onBg").value,
        onSurface = animateColorAsState(target.onSurface, spec, label = "onSurf").value,
        onSurfaceVariant = animateColorAsState(target.onSurfaceVariant, spec, label = "onVar").value,
    )
}
