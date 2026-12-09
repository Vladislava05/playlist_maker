package ru.kater1nart.playlistmaker
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.kater1nart.playlistmaker.data.database.*
import ru.kater1nart.playlistmaker.domain.model.Track
class RoomPersistenceTest {
 @Test fun favoritesAndManyPlaylistMembershipsSurviveDatabaseReopening() = runBlocking {
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val name="persistence-contract.db"; context.deleteDatabase(name)
  var db=Room.databaseBuilder(context,AppDatabase::class.java,name).build()
  try {
   var store=RoomLibraryStorage(db)
   val first=store.addNewPlaylist("Road", "Trip", null)
   val second=store.addNewPlaylist("Evening", "Rest", null)
   assertTrue(first>0);assertNotEquals(first,second)
   val track=Track(6781080934,"Bohemian Rhapsody","Queen","05:55","https://example.test/art.jpg")
   store.updateTrackFavoriteStatus(track,true)
   assertTrue(store.addTrackToPlaylist(track,first));assertFalse(store.addTrackToPlaylist(track,first))
   assertTrue(store.addTrackToPlaylist(track,second))
   db.close();db=Room.databaseBuilder(context,AppDatabase::class.java,name).build();store=RoomLibraryStorage(db)
   assertEquals(listOf(track.copy(favorite=true)),store.getFavoriteTracks().first())
   assertEquals(listOf(track.copy(favorite=true)),store.getPlaylist(first).first()!!.tracks)
   assertEquals("Trip",store.getPlaylist(first).first()!!.description)
   store.removeTrackFromPlaylist(track.id,first)
   assertTrue(store.getPlaylist(first).first()!!.tracks.isEmpty())
   assertEquals(listOf(track.copy(favorite=true)),store.getPlaylist(second).first()!!.tracks)
   store.updateTrackFavoriteStatus(track,false)
   assertTrue(store.getFavoriteTracks().first().isEmpty())
   assertEquals(listOf(track),store.getPlaylist(second).first()!!.tracks)
   store.deletePlaylistById(second)
   assertNull(store.getPlaylist(second).first())
   assertEquals(listOf(first),store.getAllPlaylists().first().map{it.id})
  } finally {db.close();context.deleteDatabase(name)}
 }
 @Test fun sameTitleDifferentIdsKeepFavoritesAndArtworkSeparate()=runBlocking {
  val context=InstrumentationRegistry.getInstrumentation().targetContext
  val db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).build()
  try {
   val store=RoomLibraryStorage(db)
   val track=Track(8,"Song","Artist","01:00","first.jpg")
   val other=track.copy(id=9,trackTime="02:00",image="second.jpg")
   store.updateTrackFavoriteStatus(track,true)
   assertNull(store.getTrackByNameAndArtist(other).first())
   store.updateTrackFavoriteStatus(other,true)
   assertEquals(setOf(8L,9L),store.getFavoriteTracks().first().map{it.id}.toSet())
   assertEquals("second.jpg",store.getTrackByNameAndArtist(other).first()!!.image)
  } finally {db.close()}
 }
}
