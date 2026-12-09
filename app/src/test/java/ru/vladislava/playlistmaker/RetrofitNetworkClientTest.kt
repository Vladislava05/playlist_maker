package ru.kater1nart.playlistmaker

import kotlinx.coroutines.*
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Assert.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.kater1nart.playlistmaker.data.DatabaseMock
import ru.kater1nart.playlistmaker.data.dto.*
import ru.kater1nart.playlistmaker.data.network.*
import ru.kater1nart.playlistmaker.data.repository.TracksRepositoryImpl
import java.util.concurrent.TimeUnit

class RetrofitNetworkClientTest {
    private val server = MockWebServer()
    private lateinit var client: RetrofitNetworkClient
    @Before fun setUp() {
        server.start()
        client = RetrofitNetworkClient(Retrofit.Builder().baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create()).build().create(ITunesApiService::class.java))
    }
    @After fun tearDown() { server.shutdown() }
    private fun reply(body: String) { server.enqueue(MockResponse().setBody(body).setHeader("Content-Type", "application/json")) }

    @Test fun decodesRealApiNamesAndPreservesArtworkAndDuration() = runBlocking {
        reply("""{"resultCount":1,"results":[{"trackId":987654321,"trackName":"Song","artistName":"Artist","trackTimeMillis":293000,"artworkUrl100":"https://example.com/cover.jpg","previewUrl":"https://example.com/preview.m4a"}]}""")
        val track = TracksRepositoryImpl(client, DatabaseMock(false)).searchTracksContains("  Битлз & Queen  ").single()
        assertEquals(987654321L, track.id)
        assertEquals("Song", track.trackName)
        assertEquals("04:53", track.trackTime)
        assertEquals("https://example.com/cover.jpg", track.image)
        val request = server.takeRequest(2, TimeUnit.SECONDS)!!
        assertEquals("GET", request.method)
        assertEquals("/search", request.requestUrl!!.encodedPath)
        assertEquals("Битлз & Queen", request.requestUrl!!.queryParameter("term"))
        assertEquals("music", request.requestUrl!!.queryParameter("media"))
        assertEquals("song", request.requestUrl!!.queryParameter("entity"))
        assertEquals("10", request.requestUrl!!.queryParameter("limit"))
    }
    @Test fun emptyResponseIsSuccessful() = runBlocking {
        reply("""{"resultCount":0,"results":[]}""")
        val response = client.doRequest(TracksSearchRequest("missing"))
        assertEquals(200, response.resultCode)
        assertTrue((response as TracksSearchResponse).results.isEmpty())
    }
    @Test fun httpErrorRetainsStatus() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(503).setBody("unavailable"))
        assertEquals(503, client.doRequest(TracksSearchRequest("song")).resultCode)
    }
    @Test fun connectionFailureIsSeparateFromEmptyResults() = runBlocking {
        server.shutdown()
        assertEquals(-1, client.doRequest(TracksSearchRequest("song")).resultCode)
    }
    @Test fun malformedJsonIsAnError() = runBlocking {
        reply("not-json")
        assertTrue(client.doRequest(TracksSearchRequest("song")).resultCode != 200)
    }
    @Test fun missingTrackIdsAreRejectedBeforeTheyBecomeDuplicateUiKeys() = runBlocking {
        reply("""{"results":[{"trackName":"First","artistName":"Artist","trackTimeMillis":1000},{"trackName":"Second","artistName":"Artist","trackTimeMillis":2000}]}""")
        assertEquals(-2, client.doRequest(TracksSearchRequest("song")).resultCode)
    }
    @Test fun duplicateTrackIdsAreRejectedBeforeReachingUi() = runBlocking {
        reply("""{"results":[{"trackId":12,"trackName":"First","artistName":"Artist","trackTimeMillis":1000},{"trackId":12,"trackName":"Second","artistName":"Artist","trackTimeMillis":2000}]}""")
        assertEquals(-2, client.doRequest(TracksSearchRequest("song")).resultCode)
    }
    @Test fun nullRequiredNameIsRejectedBeforeReachingDomain() = runBlocking {
        reply("""{"results":[{"trackId":12,"trackName":null,"artistName":"Artist","trackTimeMillis":1000}]}""")
        assertEquals(-2, client.doRequest(TracksSearchRequest("song")).resultCode)
    }
    @Test fun unsupportedRequestDoesNotUseNetwork() = runBlocking {
        assertEquals(400, client.doRequest(Any()).resultCode)
        assertEquals(0, server.requestCount)
    }
    @Test fun cancellingCoroutineCancelsPendingCallInsteadOfReturningError() = runBlocking {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        var returnedResponse = false
        val job = launch(Dispatchers.IO) {
            client.doRequest(TracksSearchRequest("song"))
            returnedResponse = true
        }
        assertNotNull(withContext(Dispatchers.IO) { server.takeRequest(2, TimeUnit.SECONDS) })
        withTimeout(2000) { job.cancelAndJoin() }
        assertTrue(job.isCancelled)
        assertFalse(returnedResponse)
    }
}
