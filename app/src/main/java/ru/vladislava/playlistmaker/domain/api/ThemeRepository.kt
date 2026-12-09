package ru.kater1nart.playlistmaker.domain.api
import kotlinx.coroutines.flow.Flow
interface ThemeRepository {
    val darkTheme: Flow<Boolean>
    suspend fun setDarkTheme(enabled: Boolean)
}
