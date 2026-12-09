package ru.kater1nart.playlistmaker.data.network

import ru.kater1nart.playlistmaker.data.Storage
import kotlinx.coroutines.delay
import ru.kater1nart.playlistmaker.data.NetworkClient
import ru.kater1nart.playlistmaker.data.dto.*

/** Sprint 5 local source. Real networking replaces this implementation in a later sprint. */
class DemoNetworkClient(private val storage: Storage = Storage()) : NetworkClient {
    override suspend fun doRequest(dto: Any): BaseResponse {
        if (dto !is TracksSearchRequest) return BaseResponse(400)
        delay(3000)
        return TracksSearchResponse(storage.search(dto.expression))
    }
}
