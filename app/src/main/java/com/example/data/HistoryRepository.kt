package com.example.data

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val historyDao: HistoryDao) {
    val allHistory: Flow<List<HistoryItem>> = historyDao.getAllHistory()
    val favorites: Flow<List<HistoryItem>> = historyDao.getFavorites()

    suspend fun addHistory(expression: String, result: String, angleMode: String) {
        if (expression.isBlank() || result.isBlank() || result.startsWith("Error")) return
        val item = HistoryItem(
            expression = expression,
            result = result,
            angleMode = angleMode
        )
        historyDao.insert(item)
    }

    suspend fun delete(item: HistoryItem) = historyDao.delete(item)

    suspend fun clearAll() = historyDao.clearAll()

    suspend fun toggleFavorite(item: HistoryItem) {
        historyDao.setFavorite(item.id, !item.isFavorite)
    }
}
