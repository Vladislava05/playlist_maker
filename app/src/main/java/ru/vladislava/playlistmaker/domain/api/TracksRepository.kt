package ru.kater1nart.playlistmaker.domain.api

import ru.kater1nart.playlistmaker.domain.model.Track

fun interface TracksRepository { suspend fun searchTracksContains(expression: String): List<Track> }
