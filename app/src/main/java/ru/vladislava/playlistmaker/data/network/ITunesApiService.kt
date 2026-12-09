package ru.kater1nart.playlistmaker.data.network

import retrofit2.http.GET
import retrofit2.http.Query
import ru.kater1nart.playlistmaker.data.dto.TracksSearchResponse

interface ITunesApiService {
    @GET("search")
    suspend fun searchTracks(@Query("term") query: String,
        @Query("media") media: String = "music", @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 10): TracksSearchResponse
}
