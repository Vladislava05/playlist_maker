package ru.kater1nart.playlistmaker.data.database

import androidx.room.withTransaction
import kotlinx.coroutines.flow.map
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.domain.model.Track

class RoomLibraryStorage(private val database: AppDatabase) : ru.kater1nart.playlistmaker.data.LibraryStorage {
    private val dao = database.libraryDao()
    override fun getAllPlaylists() = dao.observePlaylists().map { list -> list.map { it.toPlaylist() } }
    override fun getPlaylist(id: Long) = dao.observePlaylist(id).map { it?.toPlaylist() }
    override fun getTrackByNameAndArtist(track: Track) = dao.observeTrack(track.id).map { it?.toTrack() }
    override fun getFavoriteTracks() = dao.observeFavorites().map { tracks -> tracks.map { it.toTrack() } }
    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?): Long {
        require(name.isNotBlank()) { "Playlist name is required" }
        return dao.insertPlaylist(PlaylistEntity(name = name.trim(), description = description, coverImageUri = coverImageUri))
    }
    override suspend fun deletePlaylistById(id: Long) { dao.deletePlaylist(id) }
    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long): Boolean = database.withTransaction {
        require(dao.playlistById(playlistId) != null) { "Playlist not found" }
        dao.insertTrackIfAbsent(track.toEntity())
        dao.insertLink(PlaylistTrackEntity(playlistId, track.id)) != -1L
    }
    override suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) { dao.removeLink(trackId, playlistId) }
    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) = database.withTransaction {
        dao.insertTrackIfAbsent(track.toEntity())
        dao.setFavorite(track.id, isFavorite)
    }
}

fun Track.toEntity() = TrackEntity(id, trackName, artistName, trackTime, image, favorite)
fun TrackEntity.toTrack() = Track(id, trackName, artistName, trackTime, image, favorite)
private fun PlaylistWithTracks.toPlaylist() = Playlist(playlist.id, playlist.name, playlist.description,
    playlist.coverImageUri, tracks.sortedBy { it.id }.map { it.toTrack() })
