package ru.kater1nart.playlistmaker.domain.api

import kotlinx.coroutines.flow.Flow
import ru.kater1nart.playlistmaker.domain.model.Playlist

interface PlaylistsRepository {
    fun getAllPlaylists(): Flow<List<Playlist>>
    fun getPlaylist(id: Long): Flow<Playlist?>
    suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String? = null): Long
    suspend fun deletePlaylistById(id: Long)
}
