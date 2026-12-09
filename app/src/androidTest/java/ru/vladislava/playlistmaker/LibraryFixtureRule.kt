package ru.kater1nart.playlistmaker

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import org.koin.core.context.GlobalContext
import ru.kater1nart.playlistmaker.data.Storage
import ru.kater1nart.playlistmaker.data.database.AppDatabase
import ru.kater1nart.playlistmaker.data.database.RoomLibraryStorage
import ru.kater1nart.playlistmaker.data.mapper.toTrack
import ru.kater1nart.playlistmaker.data.preferences.SearchHistoryPreferences

/** Known course fixtures are inserted into real stores before the Activity is created. */
class LibraryFixtureRule : TestRule {
    override fun apply(base: Statement, description: Description) = object : Statement() {
        override fun evaluate() {
            runBlocking { withContext(Dispatchers.IO) {
                val koin = GlobalContext.get()
                val database = koin.get<AppDatabase>()
                database.clearAllTables()
                database.openHelper.writableDatabase.execSQL("DELETE FROM sqlite_sequence")
                val store = RoomLibraryStorage(database)
                store.addNewPlaylist("Best songs 2021", "My favorite tracks", null)
                store.addNewPlaylist("Summer Party", "Beach vibes", null)
                Storage().search("The Beatles").forEach { store.updateTrackFavoriteStatus(it.toTrack(), false) }
                val preferences = koin.get<DataStore<Preferences>>()
                preferences.edit { it.clear() }
                val history = SearchHistoryPreferences(preferences)
                listOf("Bruno Mars", "Queen", "Rammstein").forEach { history.addEntry(it) }
            } }
            base.evaluate()
        }
    }
}
