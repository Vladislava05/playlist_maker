package ru.kater1nart.playlistmaker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first

class SearchHistoryPreferences(private val dataStore: DataStore<Preferences>) : ru.kater1nart.playlistmaker.data.SearchHistoryStorage {
    override suspend fun getHistory() = getEntries()
    override suspend fun addToHistory(word: String) = addEntry(word)
    private val gson = Gson()
    private val historyKey = stringPreferencesKey("search_history_json")

    suspend fun addEntry(word: String) {
        val query = word.trim()
        if (query.isEmpty()) return
        // JSON preserves commas and line breaks; edit makes concurrent updates atomic.
        dataStore.edit { preferences ->
            val history = decode(preferences[historyKey]).filterNot { it == query }
            preferences[historyKey] = gson.toJson((listOf(query) + history).take(10))
        }
    }

    suspend fun getEntries(): List<String> {
        val preferences = dataStore.data.catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }.first()
        return decode(preferences[historyKey])
    }

    private fun decode(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            gson.fromJson(json, Array<String>::class.java)?.toList().orEmpty()
                .filterNotNull().filter { it.isNotBlank() }.distinct().take(10)
        }.getOrDefault(emptyList())
    }
}
