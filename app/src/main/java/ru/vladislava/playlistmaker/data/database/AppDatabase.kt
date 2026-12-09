package ru.kater1nart.playlistmaker.data.database
import androidx.room.*
@Entity(tableName = "tracks")
data class TrackEntity(@PrimaryKey val id: Long, val trackName: String, val artistName: String,
 val trackTime: String, val image: String, val favorite: Boolean = false)
@Entity(tableName = "playlists")
data class PlaylistEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0,
 val name: String, val description: String, val coverImageUri: String?)
@Entity(tableName = "playlist_tracks", primaryKeys = ["playlistId", "trackId"], foreignKeys = [
 ForeignKey(entity = PlaylistEntity::class, parentColumns = ["id"], childColumns = ["playlistId"], onDelete = ForeignKey.CASCADE),
 ForeignKey(entity = TrackEntity::class, parentColumns = ["id"], childColumns = ["trackId"], onDelete = ForeignKey.CASCADE)
], indices = [Index("trackId")])
data class PlaylistTrackEntity(val playlistId: Long, val trackId: Long)
@Database(entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() { abstract fun libraryDao(): LibraryDao }
