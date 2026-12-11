package com.example.data.local

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val historyDao: HistoryDao) {
    val allHistory: Flow<List<HistoryEntity>> = historyDao.getAllHistory()
    val latestHistory: Flow<HistoryEntity?> = historyDao.getLatestHistory()
    val historyCount: Flow<Int> = historyDao.getCount()

    suspend fun saveCalculation(toolType: String, expression: String, result: String) {
        if (expression.isBlank() || result.isBlank()) return
        historyDao.insert(
            HistoryEntity(
                toolType = toolType,
                expression = expression,
                result = result,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteEntry(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearAll() {
        historyDao.clearAll()
    }
}
