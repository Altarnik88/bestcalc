package com.altarnik88.calculator.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.altarnik88.calculator.R
import com.altarnik88.calculator.data.Settings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: Settings,
    onChange: (Settings) -> Unit,
    onBack: () -> Unit,
    onAbout: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.settings_title),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            item { SettingsSectionHeader(stringResource(R.string.settings_section_behavior)) }
            item { RoundingRow(settings.maxFractionDigits) { onChange(settings.withRounding(it)) } }
            item { VibrationSliderRow(settings.vibrationMs) { onChange(settings.withVibration(it)) } }
            item { SettingsSectionHeader(stringResource(R.string.settings_section_interface)) }
            item { ResultFieldRow(settings.resultFieldEnabled) { onChange(settings.withResultField(it)) } }
            item { HistoryBlockRow(settings.historyBlockEnabled) { onChange(settings.withHistoryBlock(it)) } }
            item { ThemeRow(settings.theme) { onChange(settings.withTheme(it)) } }
            item { SettingsSectionHeader(stringResource(R.string.settings_section_other)) }
            item { KeepAwakeRow(settings.keepAwake) { onChange(settings.withKeepAwake(it)) } }
            item { AboutRow(onAbout) }
        }
    }
}
