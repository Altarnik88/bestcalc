package com.altarnik88.calculator.data

import android.content.Context
import com.altarnik88.calculator.data.local.CalculatorDatabase
import com.altarnik88.calculator.data.local.DataStoreSettingsRepository
import com.altarnik88.calculator.data.local.RoomHistoryRepository
import com.altarnik88.calculator.data.local.settingsDataStore

fun createHistoryRepository(context: Context): HistoryRepository {
    val db = CalculatorDatabase.create(context)
    return RoomHistoryRepository(db.historyDao(), db)
}

fun createSettingsRepository(context: Context): SettingsRepository {
    return DataStoreSettingsRepository(context.settingsDataStore)
}
