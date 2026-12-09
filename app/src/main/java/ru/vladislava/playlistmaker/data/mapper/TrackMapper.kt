package ru.kater1nart.playlistmaker.data.mapper

import java.util.Locale
import ru.kater1nart.playlistmaker.data.dto.TrackDto
import ru.kater1nart.playlistmaker.domain.model.Track

fun TrackDto.toTrack(): Track {
    val seconds = trackTimeMillis / 1000
    return Track(id, trackName, artistName, String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60), image = image.orEmpty())
}
