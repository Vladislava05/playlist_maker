package ru.kater1nart.playlistmaker

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test
import ru.kater1nart.playlistmaker.data.NetworkClient
import ru.kater1nart.playlistmaker.data.dto.*
import ru.kater1nart.playlistmaker.data.network.DemoNetworkClient
import ru.kater1nart.playlistmaker.data.repository.TracksRepositoryImpl
import java.io.IOException
import ru.kater1nart.playlistmaker.data.DatabaseMock

@OptIn(ExperimentalCoroutinesApi::class)
class TracksRepositoryTest {
    @Test fun searchesCaseInsensitiveByNameAndFormatsTime() = runTest {
        val repo = TracksRepositoryImpl(DemoNetworkClient(), DatabaseMock(false))
        val tracks = repo.searchTracksContains("  yEsTeRdAy  ")
        assertEquals(1, tracks.size); assertEquals(1L, tracks.single().id)
        assertEquals("02:05", tracks.single().trackTime)
    }
    @Test fun artistQueryFindsAllEightTracks() = runTest {
        val tracks = TracksRepositoryImpl(DemoNetworkClient(), DatabaseMock(false)).searchTracksContains("beatles")
        assertEquals(8, tracks.size); assertEquals("04:19", tracks.last().trackTime)
    }
    @Test fun unknownQueryReturnsEmptyList() = runTest {
        assertTrue(TracksRepositoryImpl(DemoNetworkClient(), DatabaseMock(false)).searchTracksContains("missing").isEmpty())
    }
    @Test fun blankQuerySkipsSource() = runTest {
        var requested = false
        val repo = TracksRepositoryImpl(NetworkClient { requested = true; TracksSearchResponse(emptyList()) }, DatabaseMock(false))
        assertTrue(repo.searchTracksContains("  ").isEmpty()); assertFalse(requested)
    }
    @Test fun sourceFailureIsNotConfusedWithEmptyResults() = runTest {
        val repo = TracksRepositoryImpl(NetworkClient { BaseResponse(503) }, DatabaseMock(false))
        try { repo.searchTracksContains("Beatles"); fail("Expected failure") }
        catch (_: IOException) { }
    }
    @Test fun identicalNamesWithDifferentApiIdsDoNotShareFavorites() = runTest {
        val db = DatabaseMock(false)
        db.updateTrackFavoriteStatus(ru.kater1nart.playlistmaker.domain.model.Track(1,"Song","Artist","02:00"), true)
        val client = NetworkClient { TracksSearchResponse(listOf(TrackDto(999,"Song","Artist",180000))) }
        val result = TracksRepositoryImpl(client,db).searchTracksContains("Song").single()
        assertEquals(999L,result.id)
        assertFalse(result.favorite)
    }
    @Test fun unsupportedRequestIsRejected() = runTest {
        assertEquals(400, DemoNetworkClient().doRequest(Any()).resultCode)
    }
}
