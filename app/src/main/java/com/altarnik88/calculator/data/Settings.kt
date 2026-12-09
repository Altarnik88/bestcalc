package com.altarnik88.calculator.data

import kotlinx.coroutines.flow.Flow

enum class ThemeMode { DARK, LIGHT, SYSTEM }

data class Settings(
    val maxFractionDigits: Int = SettingsDefaults.MAX_FRACTION_DIGITS,
    val theme: ThemeMode = SettingsDefaults.THEME,
    val resultFieldEnabled: Boolean = SettingsDefaults.RESULT_FIELD_ENABLED,
    val historyBlockEnabled: Boolean = SettingsDefaults.HISTORY_BLOCK_ENABLED,
    val vibrationMs: Int = SettingsDefaults.VIBRATION_MS,
    val keepAwake: Boolean = SettingsDefaults.KEEP_AWAKE,
)

object SettingsDefaults {
    const val MAX_FRACTION_DIGITS: Int = 6
    val THEME: ThemeMode = ThemeMode.DARK
    const val RESULT_FIELD_ENABLED: Boolean = true
    const val HISTORY_BLOCK_ENABLED: Boolean = true
    const val VIBRATION_MS: Int = 20
    const val KEEP_AWAKE: Boolean = false
    const val MIN_FRACTION_DIGITS: Int = 0
    const val MAX_FRACTION_DIGITS_LIMIT: Int = 15
    const val MIN_VIBRATION_MS: Int = 0
    const val MAX_VIBRATION_MS: Int = 100
}

interface SettingsRepository {
    fun observe(): Flow<Settings>
    suspend fun get(): Settings
    suspend fun set(settings: Settings)
}
