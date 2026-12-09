package ru.kater1nart.playlistmaker.domain.api

interface SearchHistoryRepository {
    suspend fun getHistory(): List<String>
    suspend fun addToHistory(word: String)
}
