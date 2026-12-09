package ru.kater1nart.playlistmaker.data.repository

import ru.kater1nart.playlistmaker.data.SearchHistoryStorage
import ru.kater1nart.playlistmaker.domain.api.SearchHistoryRepository

class SearchHistoryRepositoryImpl(private val database: SearchHistoryStorage) : SearchHistoryRepository {
    override suspend fun getHistory() = database.getHistory()
    override suspend fun addToHistory(word: String) = database.addToHistory(word)
}
