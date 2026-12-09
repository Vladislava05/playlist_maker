package ru.kater1nart.playlistmaker.data.network

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import ru.kater1nart.playlistmaker.data.NetworkClient
import ru.kater1nart.playlistmaker.data.dto.BaseResponse
import ru.kater1nart.playlistmaker.data.dto.TracksSearchRequest
import ru.kater1nart.playlistmaker.data.dto.TracksSearchResponse
import java.io.IOException

class RetrofitNetworkClient(private val api: ITunesApiService) : NetworkClient {
    override suspend fun doRequest(dto: Any): BaseResponse {
        if (dto !is TracksSearchRequest) return BaseResponse(400)
        return try {
            val response = api.searchTracks(dto.expression)
            require(response.results.all {
                it.id > 0 && !it.trackName.isNullOrBlank() && !it.artistName.isNullOrBlank() && it.trackTimeMillis >= 0
            }) { "Invalid track data" }
            require(response.results.map { it.id }.distinct().size == response.results.size) { "Duplicate track IDs" }
            // Gson can allocate without constructors. HTTP success comes from Retrofit,
            // not an uninitialized (or server-supplied) BaseResponse field.
            TracksSearchResponse(response.results)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (http: HttpException) {
            BaseResponse(http.code())
        } catch (_: IOException) {
            BaseResponse(-1)
        } catch (_: Exception) {
            BaseResponse(-2)
        }
    }
}
