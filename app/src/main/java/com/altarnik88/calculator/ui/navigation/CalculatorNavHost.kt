package com.altarnik88.calculator.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.altarnik88.calculator.ui.calculator.CalculatorScreen
import com.altarnik88.calculator.ui.calculator.CalculatorViewModel
import com.altarnik88.calculator.ui.settings.AboutScreen
import com.altarnik88.calculator.ui.settings.SettingsScreen

@Composable
fun CalculatorNavHost(viewModel: CalculatorViewModel) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    NavHost(navController = navController, startDestination = "calculator") {
        composable("calculator") {
            CalculatorScreen(
                viewModel = viewModel,
                onOpenSettings = { navController.navigate("settings") },
            )
        }
        composable("settings") {
            SettingsScreen(
                settings = settings,
                onChange = viewModel::setSettings,
                onBack = { navController.popBackStack() },
                onAbout = { navController.navigate("about") },
            )
        }
        composable("about") {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
