package ru.kater1nart.playlistmaker.domain.api

fun interface CoverImageImporter {
    suspend fun importImage(sourceUri: String): String
    suspend fun discardImage(localUri: String) {}
}
