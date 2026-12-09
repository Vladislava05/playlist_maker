package ru.kater1nart.playlistmaker.domain.model

data class Playlist(val id: Long = 0, val name: String, val description: String,
    val coverImageUri: String? = null, val tracks: List<Track> = emptyList()) {
    val durationMinutes: Long get() = tracks.sumOf { track ->
        val parts = track.trackTime.split(":")
        if (parts.size == 2) (parts[0].toLongOrNull() ?: 0) * 60 + (parts[1].toLongOrNull() ?: 0) else 0
    } / 60
}
