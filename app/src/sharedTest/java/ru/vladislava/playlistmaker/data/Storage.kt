package ru.kater1nart.playlistmaker.data

import ru.kater1nart.playlistmaker.data.dto.TrackDto

/** Local search catalog used until the networking sprint. */
class Storage {
    fun search(expression: String): List<TrackDto> {
        val query = expression.trim()
        return if (query.isBlank()) emptyList() else tracks.filter {
            it.trackName.contains(query, ignoreCase = true) || it.artistName.contains(query, ignoreCase = true)
        }
    }

    private val tracks = listOf(
        TrackDto(1, "Yesterday (Remastered 2009)", "The Beatles", 125000L),
        TrackDto(2, "Here Comes The Sun (Remastered 2009)", "The Beatles", 187000L),
        TrackDto(3, "No Reply", "The Beatles", 152000L),
        TrackDto(4, "Let It Be", "The Beatles", 243000L),
        TrackDto(5, "Girl", "The Beatles", 138000L),
        TrackDto(6, "Michelle", "The Beatles", 167000L),
        TrackDto(7, "Eleanor Rigby", "The Beatles", 198000L),
        TrackDto(8, "Come Together", "The Beatles", 259000L)
    )
}
