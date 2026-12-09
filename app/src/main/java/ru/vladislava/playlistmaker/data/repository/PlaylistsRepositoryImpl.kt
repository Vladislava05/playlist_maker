package ru.kater1nart.playlistmaker.data.repository

import ru.kater1nart.playlistmaker.data.LibraryStorage
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository

class PlaylistsRepositoryImpl(private val database: LibraryStorage) : PlaylistsRepository {
    override fun getAllPlaylists() = database.getAllPlaylists()
    override fun getPlaylist(id: Long) = database.getPlaylist(id)
    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?) = database.addNewPlaylist(name, description, coverImageUri)
    override suspend fun deletePlaylistById(id: Long) = database.deletePlaylistById(id)
}
