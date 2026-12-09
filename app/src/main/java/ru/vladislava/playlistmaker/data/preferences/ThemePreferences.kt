package ru.kater1nart.playlistmaker.data.preferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import ru.kater1nart.playlistmaker.domain.api.ThemeRepository
class ThemePreferences(private val store: DataStore<Preferences>) : ThemeRepository {
    private val key=booleanPreferencesKey("dark_theme")
    override val darkTheme=store.data.catch { if(it is IOException) emit(emptyPreferences()) else throw it }.map { it[key] ?: false }
    override suspend fun setDarkTheme(enabled: Boolean) { store.edit { it[key]=enabled } }
}
