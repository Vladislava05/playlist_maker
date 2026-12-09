package ru.kater1nart.playlistmaker

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.kater1nart.playlistmaker.domain.model.Playlist
import ru.kater1nart.playlistmaker.domain.model.Track

class PlaylistDurationTest {
    @Test fun sumsSecondsBeforeRoundingWholePlaylistToMinutes() {
        val tracks = listOf("01:59","02:01","00:59").mapIndexed { i,time -> Track(i.toLong(),"Song","Artist",time) }
        assertEquals(4L,Playlist(name="Road",description="",tracks=tracks).durationMinutes)
        assertEquals(0L,Playlist(name="Empty",description="").durationMinutes)
    }
}
