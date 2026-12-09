package ru.kater1nart.playlistmaker.domain.model

data class Track(val id: Long, val trackName: String, val artistName: String, val trackTime: String,
    val image: String = "", val favorite: Boolean = false)
