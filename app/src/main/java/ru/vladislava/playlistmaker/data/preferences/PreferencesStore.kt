package ru.kater1nart.playlistmaker.data.preferences
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
val Context.playlistPreferences by preferencesDataStore(name = "playlist_settings")
