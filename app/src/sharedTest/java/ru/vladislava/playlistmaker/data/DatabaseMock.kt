package ru.kater1nart.playlistmaker.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ru.kater1nart.playlistmaker.data.mapper.toTrack
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.domain.model.Track

/** Shared in-memory storage for the course stage before Room. */
class DatabaseMock(seedData: Boolean = true) : LibraryStorage, SearchHistoryStorage {
    private val lock = Any()
    private val history = mutableListOf<String>()
    private val tracks = linkedMapOf<Long, Track>()
    private val playlists = linkedMapOf<Long, Playlist>()
    private val links = linkedSetOf<Pair<Long, Long>>()
    private val revision = MutableStateFlow(0L)
    private var playlistId = 0L

    init {
        if (seedData) {
            Storage().search("The Beatles").forEach { tracks[it.id] = it.toTrack() }
            playlists[1] = Playlist(1,"Best songs 2021","My favorite tracks")
            playlists[2] = Playlist(2,"Summer Party","Beach vibes")
            playlistId = 2
            history.addAll(listOf("Rammstein", "Queen", "Bruno Mars"))
        }
    }

    override suspend fun getHistory(): List<String> = synchronized(lock) { history.toList() }
    override suspend fun addToHistory(word: String) = synchronized(lock) {
        val query = word.trim()
        if (query.isNotBlank()) { history.remove(query); history.add(0, query) }
    }

    private fun playlistSnapshot(id: Long): Playlist? = playlists[id]?.let { playlist ->
        val ids = links.filter { it.first == id }.map { it.second }
        playlist.copy(tracks = ids.mapNotNull { tracks[it] })
    }
    private fun <T> observe(delayMillis: Long = 0, read: () -> T): Flow<T> = revision.map {
        if (delayMillis > 0) delay(delayMillis)
        synchronized(lock) { read() }
    }
    override fun getAllPlaylists(): Flow<List<Playlist>> = observe(500) { playlists.keys.mapNotNull(::playlistSnapshot) }
    override fun getPlaylist(id: Long): Flow<Playlist?> = observe { playlistSnapshot(id) }
    override fun getTrackByNameAndArtist(track: Track): Flow<Track?> = observe {
        // iTunes IDs identify recordings. Equal titles/artists can belong to different releases.
        tracks[track.id]
    }
    override fun getFavoriteTracks(): Flow<List<Track>> = observe(300) { tracks.values.filter { it.favorite } }

    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?): Long = synchronized(lock) {
        require(name.isNotBlank()) { "Playlist name is required" }
        val id = ++playlistId
        playlists[id] = Playlist(id, name.trim(), description, coverImageUri)
        revision.value++
        id
    }
    override suspend fun deletePlaylistById(id: Long): Unit = synchronized(lock) {
        playlists.remove(id)
        links.removeAll { it.first == id }
        revision.value++
    }
    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long): Boolean = synchronized(lock) {
        require(playlists.containsKey(playlistId)) { "Playlist not found" }
        tracks.putIfAbsent(track.id, track)
        val added = links.add(playlistId to track.id)
        if (added) revision.value++
        added
    }
    override suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) = synchronized(lock) {
        if (links.remove(playlistId to trackId)) revision.value++
    }
    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean): Unit = synchronized(lock) {
        tracks[track.id] = (tracks[track.id] ?: track).copy(favorite = isFavorite)
        revision.value++
    }
}
