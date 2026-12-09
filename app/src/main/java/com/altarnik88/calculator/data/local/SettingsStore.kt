package com.altarnik88.calculator.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.altarnik88.calculator.data.Settings
import com.altarnik88.calculator.data.SettingsDefaults
import com.altarnik88.calculator.data.SettingsRepository
import com.altarnik88.calculator.data.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

internal object SettingsKeys {
    val MaxFractionDigits = intPreferencesKey("max_fraction_digits")
    val Theme = stringPreferencesKey("theme")
    val ResultFieldEnabled = booleanPreferencesKey("result_field_enabled")
    val HistoryBlockEnabled = booleanPreferencesKey("history_block_enabled")
    val VibrationMs = intPreferencesKey("vibration_ms")
    val KeepAwake = booleanPreferencesKey("keep_awake")
}

class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {
    override fun observe(): Flow<Settings> = dataStore.data.map { it.toSettings() }

    override suspend fun get(): Settings = dataStore.data.first().toSettings()

    override suspend fun set(settings: Settings) {
        val normalized = settings.normalized()
        dataStore.edit { prefs ->
            prefs[SettingsKeys.MaxFractionDigits] = normalized.maxFractionDigits
            prefs[SettingsKeys.Theme] = normalized.theme.name
            prefs[SettingsKeys.ResultFieldEnabled] = normalized.resultFieldEnabled
            prefs[SettingsKeys.HistoryBlockEnabled] = normalized.historyBlockEnabled
            prefs[SettingsKeys.VibrationMs] = normalized.vibrationMs
            prefs[SettingsKeys.KeepAwake] = normalized.keepAwake
        }
    }
}

private fun Settings.normalized(): Settings = copy(
    maxFractionDigits = maxFractionDigits.coerceIn(
        SettingsDefaults.MIN_FRACTION_DIGITS,
        SettingsDefaults.MAX_FRACTION_DIGITS_LIMIT,
    ),
    vibrationMs = vibrationMs.coerceIn(
        SettingsDefaults.MIN_VIBRATION_MS,
        SettingsDefaults.MAX_VIBRATION_MS,
    ),
)

private fun Preferences.toSettings(): Settings {
    val theme = when (this[SettingsKeys.Theme]) {
        ThemeMode.LIGHT.name -> ThemeMode.LIGHT
        ThemeMode.SYSTEM.name -> ThemeMode.SYSTEM
        ThemeMode.DARK.name -> ThemeMode.DARK
        else -> ThemeMode.DARK
    }
    return Settings(
        maxFractionDigits = this[SettingsKeys.MaxFractionDigits]
            ?: SettingsDefaults.MAX_FRACTION_DIGITS,
        theme = theme,
        resultFieldEnabled = this[SettingsKeys.ResultFieldEnabled]
            ?: SettingsDefaults.RESULT_FIELD_ENABLED,
        historyBlockEnabled = this[SettingsKeys.HistoryBlockEnabled]
            ?: SettingsDefaults.HISTORY_BLOCK_ENABLED,
        vibrationMs = this[SettingsKeys.VibrationMs]
            ?: SettingsDefaults.VIBRATION_MS,
        keepAwake = this[SettingsKeys.KeepAwake]
            ?: SettingsDefaults.KEEP_AWAKE,
    ).normalized()
}
