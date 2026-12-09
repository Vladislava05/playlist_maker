package ru.kater1nart.playlistmaker.data.repository

import ru.kater1nart.playlistmaker.data.NetworkClient
import ru.kater1nart.playlistmaker.data.dto.TracksSearchRequest
import ru.kater1nart.playlistmaker.data.dto.TracksSearchResponse
import ru.kater1nart.playlistmaker.domain.api.TracksLibraryRepository
import ru.kater1nart.playlistmaker.data.LibraryStorage
import ru.kater1nart.playlistmaker.data.mapper.toTrack
import kotlinx.coroutines.flow.first
import ru.kater1nart.playlistmaker.domain.model.Track
import java.io.IOException

class TracksRepositoryImpl(private val networkClient: NetworkClient, private val database: LibraryStorage) : TracksLibraryRepository {
    override suspend fun searchTracksContains(expression: String): List<Track> {
        if (expression.isBlank()) return emptyList()
        val response = networkClient.doRequest(TracksSearchRequest(expression.trim()))
        if (response.resultCode != 200 || response !is TracksSearchResponse) throw IOException("Track source unavailable")
        return response.results.map { dto ->
            val track = dto.toTrack()
            track.copy(favorite = database.getTrackByNameAndArtist(track).first()?.favorite ?: false)
        }
    }
    override fun getTrackByNameAndArtist(track: Track) = database.getTrackByNameAndArtist(track)
    override fun getFavoriteTracks() = database.getFavoriteTracks()
    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long) = database.addTrackToPlaylist(track, playlistId)
    override suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) = database.removeTrackFromPlaylist(trackId, playlistId)
    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) = database.updateTrackFavoriteStatus(track, isFavorite)

}
