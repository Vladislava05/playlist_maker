package ru.kater1nart.playlistmaker.data
import kotlinx.coroutines.flow.Flow
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.domain.model.Track
interface LibraryStorage {
 fun getAllPlaylists(): Flow<List<Playlist>>
 fun getPlaylist(id: Long): Flow<Playlist?>
 fun getTrackByNameAndArtist(track: Track): Flow<Track?>
 fun getFavoriteTracks(): Flow<List<Track>>
 suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?): Long
 suspend fun deletePlaylistById(id: Long)
 suspend fun addTrackToPlaylist(track: Track, playlistId: Long): Boolean
 suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long)
 suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean)
}
interface SearchHistoryStorage {
 suspend fun getHistory(): List<String>
 suspend fun addToHistory(word: String)
}
