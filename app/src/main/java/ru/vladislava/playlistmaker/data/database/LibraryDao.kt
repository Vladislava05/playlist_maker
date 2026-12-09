package ru.kater1nart.playlistmaker.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class PlaylistWithTracks(
    @Embedded val playlist: PlaylistEntity,
    @Relation(parentColumn = "id", entityColumn = "id", associateBy = Junction(
        value = PlaylistTrackEntity::class, parentColumn = "playlistId", entityColumn = "trackId"))
    val tracks: List<TrackEntity>,
)

@Dao
interface LibraryDao {
    @Query("SELECT EXISTS(SELECT 1 FROM playlists WHERE coverImageUri = :uri)") suspend fun isCoverReferenced(uri: String): Boolean
    @Insert suspend fun insertPlaylist(playlist: PlaylistEntity): Long
    @Query("SELECT * FROM playlists WHERE id = :id") suspend fun playlistById(id: Long): PlaylistEntity?
    @Query("DELETE FROM playlists WHERE id = :id") suspend fun deletePlaylist(id: Long)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertTrackIfAbsent(track: TrackEntity): Long
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertLink(link: PlaylistTrackEntity): Long
    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeLink(trackId: Long, playlistId: Long)
    @Query("UPDATE tracks SET favorite = :favorite WHERE id = :id") suspend fun setFavorite(id: Long, favorite: Boolean)
    @Query("SELECT * FROM tracks WHERE id = :id") fun observeTrack(id: Long): Flow<TrackEntity?>
    @Query("SELECT * FROM tracks WHERE favorite = 1 ORDER BY id") fun observeFavorites(): Flow<List<TrackEntity>>
    @Transaction @Query("SELECT * FROM playlists ORDER BY id") fun observePlaylists(): Flow<List<PlaylistWithTracks>>
    @Transaction @Query("SELECT * FROM playlists WHERE id = :id") fun observePlaylist(id: Long): Flow<PlaylistWithTracks?>
}
