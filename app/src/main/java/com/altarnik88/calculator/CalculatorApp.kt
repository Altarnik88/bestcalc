package com.altarnik88.calculator

import android.app.Application
import com.altarnik88.calculator.data.HistoryRepository
import com.altarnik88.calculator.data.SettingsRepository
import com.altarnik88.calculator.data.createHistoryRepository
import com.altarnik88.calculator.data.createSettingsRepository

class CalculatorApp : Application() {
    lateinit var historyRepository: HistoryRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        historyRepository = createHistoryRepository(this)
        settingsRepository = createSettingsRepository(this)
    }
}
