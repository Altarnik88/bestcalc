package com.altarnik88.calculator.data

import kotlinx.coroutines.flow.Flow

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val comment: String,
    val createdAt: Long,
)

interface HistoryRepository {
    fun observe(): Flow<List<HistoryEntry>>

    suspend fun list(): List<HistoryEntry>

    suspend fun add(
        expression: String,
        result: String,
        comment: String = "",
        createdAt: Long = System.currentTimeMillis(),
    ): Long

    suspend fun updateComment(id: Long, comment: String)

    suspend fun remove(id: Long)

    suspend fun clear()

    companion object {
        const val MAX_ENTRIES: Int = 500
        const val MAX_COMMENT: Int = 200
    }
}
