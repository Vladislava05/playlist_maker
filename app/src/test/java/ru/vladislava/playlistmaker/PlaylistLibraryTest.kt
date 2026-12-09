package ru.kater1nart.playlistmaker

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import ru.kater1nart.playlistmaker.data.DatabaseMock
import ru.kater1nart.playlistmaker.data.repository.PlaylistsRepositoryImpl
import ru.kater1nart.playlistmaker.domain.model.Track

class PlaylistLibraryTest {
    private val track = Track(1, "Yesterday", "The Beatles", "02:05")

    @Test fun seededDatabaseContainsCourseDemoData() = runTest {
        val db = DatabaseMock()
        assertEquals(listOf("Best songs 2021", "Summer Party"), db.getAllPlaylists().first().map { it.name })
        assertEquals(listOf("Rammstein", "Queen", "Bruno Mars"), db.getHistory())
        assertNotNull(db.getTrackByNameAndArtist(track).first())
    }
    @Test fun creationAssignsUniqueIdsAndTrimsRequiredName() = runTest {
        val repo = PlaylistsRepositoryImpl(DatabaseMock(false))
        val a = repo.addNewPlaylist("  Road  ", "Driving")
        val b = repo.addNewPlaylist("Road", "Another")
        assertTrue(a > 0); assertNotEquals(a, b)
        val saved = repo.getPlaylist(a).first()!!
        assertEquals("Road", saved.name); assertEquals("Driving", saved.description)
    }
    @Test fun blankNameDoesNotCreatePlaylist() = runTest {
        val repo = PlaylistsRepositoryImpl(DatabaseMock(false))
        try { repo.addNewPlaylist("  ", ""); fail("Blank name must be rejected") }
        catch (_: IllegalArgumentException) { }
        assertTrue(repo.getAllPlaylists().first().isEmpty())
    }
    @Test fun duplicateTrackLinkIsIgnoredAndFavoriteSurvivesAdding() = runTest {
        val db = DatabaseMock(false)
        val id = db.addNewPlaylist("One", "", null)
        db.updateTrackFavoriteStatus(track, true)
        assertTrue(db.addTrackToPlaylist(track, id))
        assertFalse(db.addTrackToPlaylist(track, id))
        val stored = db.getPlaylist(id).first()!!.tracks.single()
        assertTrue(stored.favorite)
        assertEquals(track.id, stored.id)
    }
    @Test fun sameTrackCanBelongToTwoPlaylistsAndRemovalOnlyRemovesOneLink() = runTest {
        val db = DatabaseMock(false)
        val a = db.addNewPlaylist("A", "", null)
        val b = db.addNewPlaylist("B", "", null)
        db.addTrackToPlaylist(track, a); db.addTrackToPlaylist(track, b)
        db.removeTrackFromPlaylist(track.id, a)
        assertTrue(db.getPlaylist(a).first()!!.tracks.isEmpty())
        assertEquals(listOf(track), db.getPlaylist(b).first()!!.tracks)
    }
    @Test fun deletingPlaylistKeepsTracksFavoritesAndOtherPlaylist() = runTest {
        val db = DatabaseMock(false)
        val a = db.addNewPlaylist("A", "", null)
        val b = db.addNewPlaylist("B", "", null)
        db.updateTrackFavoriteStatus(track, true)
        db.addTrackToPlaylist(track, a); db.addTrackToPlaylist(track, b)
        db.deletePlaylistById(a)
        assertNull(db.getPlaylist(a).first())
        assertTrue(db.getPlaylist(b).first()!!.tracks.single().favorite)
        assertTrue(db.getFavoriteTracks().first().single().favorite)
    }
    @Test fun favoriteCanBeRemovedAndReturnedSnapshotsRemainIndependent() = runTest {
        val db = DatabaseMock(false)
        db.updateTrackFavoriteStatus(track, true)
        val before = db.getFavoriteTracks().first()
        db.updateTrackFavoriteStatus(track, false)
        assertTrue(db.getFavoriteTracks().first().isEmpty())
        assertTrue(before.single().favorite)
        assertFalse(db.getTrackByNameAndArtist(track).first()!!.favorite)
    }
    @Test fun unknownPlaylistIsRejectedWithoutStoringLink() = runTest {
        val db = DatabaseMock(false)
        try { db.addTrackToPlaylist(track, 999); fail("Unknown playlist must be rejected") }
        catch (_: IllegalArgumentException) { }
        assertNull(db.getPlaylist(999).first())
    }
}
