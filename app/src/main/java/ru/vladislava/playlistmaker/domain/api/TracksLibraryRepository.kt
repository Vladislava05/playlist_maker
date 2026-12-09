package ru.kater1nart.playlistmaker.domain.api

import kotlinx.coroutines.flow.Flow
import ru.kater1nart.playlistmaker.domain.model.Track

interface TracksLibraryRepository : TracksRepository {
    fun getTrackByNameAndArtist(track: Track): Flow<Track?>
    fun getFavoriteTracks(): Flow<List<Track>>
    suspend fun addTrackToPlaylist(track: Track, playlistId: Long): Boolean
    suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long)
    suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean)
}
