package com.altarnik88.calculator

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altarnik88.calculator.data.Settings
import com.altarnik88.calculator.data.ThemeMode
import com.altarnik88.calculator.ui.calculator.CalculatorViewModel
import com.altarnik88.calculator.ui.navigation.CalculatorNavHost
import com.altarnik88.calculator.ui.theme.CalculatorTheme
import com.altarnik88.calculator.ui.theme.StageDark
import com.altarnik88.calculator.ui.theme.StageLight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        applyEdgeToEdge(dark = true)
        super.onCreate(savedInstanceState)
        val app = application as CalculatorApp
        setContent {
            val settings by app.settingsRepository.observe()
                .collectAsStateWithLifecycle(initialValue = Settings())
            val darkTheme = when (settings.theme) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            DisposableEffect(darkTheme) {
                applyEdgeToEdge(darkTheme)
                onDispose {}
            }
            KeepScreenOn(enabled = settings.keepAwake)
            CalculatorTheme(themeMode = settings.theme) {
                val viewModel: CalculatorViewModel = viewModel(
                    factory = CalculatorViewModel.Factory(
                        app.historyRepository,
                        app.settingsRepository,
                    ),
                )
                CalculatorNavHost(viewModel)
            }
        }
    }

    private fun applyEdgeToEdge(dark: Boolean) {
        val color = if (dark) StageDark.toArgb() else StageLight.toArgb()
        val status = if (dark) {
            SystemBarStyle.dark(color)
        } else {
            SystemBarStyle.light(color, color)
        }
        val navigation = if (dark) {
            SystemBarStyle.dark(color)
        } else {
            SystemBarStyle.light(color, color)
        }
        enableEdgeToEdge(statusBarStyle = status, navigationBarStyle = navigation)
    }
}

@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        val window = (view.context as ComponentActivity).window
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}
