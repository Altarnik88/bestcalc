package com.altarnik88.calculator.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.altarnik88.calculator.data.local.DataStoreSettingsRepository
import com.altarnik88.calculator.data.local.SettingsKeys
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File

class SettingsRepositoryTest {
    private lateinit var file: File
    private lateinit var scope: CoroutineScope
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repo: SettingsRepository

    @Before
    fun setUp() {
        val dir = File(System.getProperty("java.io.tmpdir"), "calc-settings-${System.nanoTime()}")
        dir.mkdirs()
        file = File(dir, "settings.preferences_pb")
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { file },
        )
        repo = DataStoreSettingsRepository(dataStore)
    }

    @After
    fun tearDown() {
        scope.cancel()
        file.parentFile?.deleteRecursively()
    }

    @Test
    fun getOnEmptyStoreReturnsDefaults() = runBlocking {
        assertEquals(defaults(), repo.get())
    }

    @Test
    fun observeBeforeSetEmitsDefaults() = runBlocking {
        val first = withTimeout(5_000) { repo.observe().first() }
        assertEquals(defaults(), first)
    }

    @Test
    fun setThemeLightKeepsOtherDefaults() = runBlocking {
        repo.set(repo.get().copy(theme = ThemeMode.LIGHT))
        val s = repo.get()
        assertEquals(ThemeMode.LIGHT, s.theme)
        assertEquals(6, s.maxFractionDigits)
        assertEquals(true, s.resultFieldEnabled)
        assertEquals(true, s.historyBlockEnabled)
        assertEquals(20, s.vibrationMs)
        assertEquals(false, s.keepAwake)
    }

    @Test
    fun themeCyclesSystemThenDark() = runBlocking {
        repo.set(repo.get().copy(theme = ThemeMode.SYSTEM))
        assertEquals(ThemeMode.SYSTEM, repo.get().theme)
        assertEquals(6, repo.get().maxFractionDigits)
        repo.set(repo.get().copy(theme = ThemeMode.DARK))
        assertEquals(ThemeMode.DARK, repo.get().theme)
        assertEquals(6, repo.get().maxFractionDigits)
    }

    @Test
    fun setMaxFractionDigitsThree() = runBlocking {
        repo.set(repo.get().copy(maxFractionDigits = 3))
        assertEquals(3, repo.get().maxFractionDigits)
    }

    @Test
    fun maxFractionDigitsSixteenClampsToFifteen() = runBlocking {
        repo.set(repo.get().copy(maxFractionDigits = 16))
        assertEquals(15, repo.get().maxFractionDigits)
    }

    @Test
    fun maxFractionDigitsNegativeClampsToZero() = runBlocking {
        repo.set(repo.get().copy(maxFractionDigits = -1))
        assertEquals(0, repo.get().maxFractionDigits)
    }

    @Test
    fun resultFieldCanBeDisabled() = runBlocking {
        repo.set(repo.get().copy(resultFieldEnabled = false))
        assertEquals(false, repo.get().resultFieldEnabled)
    }

    @Test
    fun historyBlockCanBeDisabled() = runBlocking {
        repo.set(repo.get().copy(historyBlockEnabled = false))
        assertEquals(false, repo.get().historyBlockEnabled)
    }

    @Test
    fun vibrationBoundsZeroAndHundredRoundTrip() = runBlocking {
        repo.set(repo.get().copy(vibrationMs = 0))
        assertEquals(0, repo.get().vibrationMs)
        repo.set(repo.get().copy(vibrationMs = 100))
        assertEquals(100, repo.get().vibrationMs)
    }

    @Test
    fun vibrationOverHundredClampsToHundred() = runBlocking {
        repo.set(repo.get().copy(vibrationMs = 101))
        assertEquals(100, repo.get().vibrationMs)
    }

    @Test
    fun keepAwakeCanBeEnabled() = runBlocking {
        repo.set(repo.get().copy(keepAwake = true))
        assertEquals(true, repo.get().keepAwake)
    }

    @Test
    fun setThemeViaCopyDoesNotResetOtherFields() = runBlocking {
        repo.set(
            repo.get().copy(
                maxFractionDigits = 3,
                vibrationMs = 50,
                resultFieldEnabled = false,
                historyBlockEnabled = false,
                keepAwake = true,
            ),
        )
        repo.set(repo.get().copy(theme = ThemeMode.LIGHT))
        val s = repo.get()
        assertEquals(ThemeMode.LIGHT, s.theme)
        assertEquals(3, s.maxFractionDigits)
        assertEquals(50, s.vibrationMs)
        assertEquals(false, s.resultFieldEnabled)
        assertEquals(false, s.historyBlockEnabled)
        assertEquals(true, s.keepAwake)
    }

    @Test
    fun newRepositoryOnSameDataStoreReadsLastSet() = runBlocking {
        repo.set(repo.get().copy(theme = ThemeMode.LIGHT, maxFractionDigits = 4))
        val other = DataStoreSettingsRepository(dataStore)
        val s = other.get()
        assertEquals(ThemeMode.LIGHT, s.theme)
        assertEquals(4, s.maxFractionDigits)
    }

    @Test
    fun observeEmitsAfterSuccessfulSet() = runBlocking {
        val initial = withTimeout(5_000) { repo.observe().first() }
        assertEquals(ThemeMode.DARK, initial.theme)
        repo.set(repo.get().copy(theme = ThemeMode.LIGHT))
        val next = withTimeout(5_000) { repo.observe().first { it.theme == ThemeMode.LIGHT } }
        assertEquals(ThemeMode.LIGHT, next.theme)
    }

    @Test
    fun repeatedGetWithoutSetIsStable() = runBlocking {
        val first = repo.get()
        val second = repo.get()
        assertEquals(first, second)
        assertEquals(defaults(), second)
        repo.set(first.copy(vibrationMs = 40))
        assertEquals(40, repo.get().vibrationMs)
        assertEquals(40, repo.get().vibrationMs)
    }

    @Test
    fun corruptVibration200IsClampedOnGetAndObserve() = runBlocking {
        dataStore.edit { it[SettingsKeys.VibrationMs] = 200 }
        assertEquals(100, repo.get().vibrationMs)
        val observed = withTimeout(5_000) { repo.observe().first { it.vibrationMs == 100 } }
        assertEquals(100, observed.vibrationMs)
    }

    @Test
    fun corruptDigitsThemeAndNegativeVibrationAreNormalizedOnRead() = runBlocking {
        dataStore.edit { prefs ->
            prefs[SettingsKeys.MaxFractionDigits] = 99
            prefs[SettingsKeys.Theme] = "NEON"
            prefs[SettingsKeys.VibrationMs] = -5
        }
        val s = repo.get()
        assertEquals(15, s.maxFractionDigits)
        assertEquals(ThemeMode.DARK, s.theme)
        assertEquals(0, s.vibrationMs)
    }

    @Test
    fun corruptNegativeDigitsClampToZero() = runBlocking {
        dataStore.edit { it[SettingsKeys.MaxFractionDigits] = -1 }
        assertEquals(0, repo.get().maxFractionDigits)
    }

    private fun defaults() = Settings(
        maxFractionDigits = 6,
        theme = ThemeMode.DARK,
        resultFieldEnabled = true,
        historyBlockEnabled = true,
        vibrationMs = 20,
        keepAwake = false,
    )
}
