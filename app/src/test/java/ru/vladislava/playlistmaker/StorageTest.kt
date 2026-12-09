package ru.kater1nart.playlistmaker
import org.junit.Assert.*
import org.junit.Test
import ru.kater1nart.playlistmaker.data.Storage
class StorageTest {
    @Test fun findsTitleAndArtistIgnoringCaseAndTrimsQuery() {
        val storage = Storage()
        assertEquals(8, storage.search("  bEaTlEs ").size)
        assertEquals(listOf(1L), storage.search("YESTERDAY").map { it.id })
    }
    @Test fun blankAndUnknownQueriesAreEmpty() {
        val storage = Storage()
        assertTrue(storage.search(" ").isEmpty())
        assertTrue(storage.search("unknown track").isEmpty())
    }
}
