package ru.kater1nart.playlistmaker
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import ru.kater1nart.playlistmaker.data.DatabaseMock
import ru.kater1nart.playlistmaker.data.network.DemoNetworkClient
import ru.kater1nart.playlistmaker.data.repository.*
import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.presentation.playlists.*
@OptIn(ExperimentalCoroutinesApi::class)
class DeletePlaylistViewModelsTest {
 private lateinit var dispatcher:TestDispatcher
 @Before fun setup(){dispatcher=StandardTestDispatcher();Dispatchers.setMain(dispatcher)}
 @After fun reset(){Dispatchers.resetMain()}
 @Test fun detailsIgnoresRepeatedTapAndCanRetryFailedDelete()=runTest {
  val db=DatabaseMock(false);val delegate=PlaylistsRepositoryImpl(db);val id=delegate.addNewPlaylist("Road","")
  var calls=0;var fail=true;val gate=CompletableDeferred<Unit>()
  val repo=object:PlaylistsRepository by delegate {
   override suspend fun deletePlaylistById(id:Long){calls++;gate.await();if(fail)error("disk");delegate.deletePlaylistById(id)}
  }
  val vm=PlaylistViewModel(repo,id,dispatcher);runCurrent()
  vm.deletePlaylist();vm.deletePlaylist();runCurrent();assertEquals(1,calls);assertTrue(vm.state.value.deleting)
  gate.complete(Unit);runCurrent();assertTrue(vm.state.value.deleteError);assertFalse(vm.state.value.deleted);assertNotNull(delegate.getPlaylist(id).first())
  fail=false;vm.deletePlaylist();runCurrent();assertTrue(vm.state.value.deleted);assertFalse(vm.state.value.deleteError);assertNull(delegate.getPlaylist(id).first())
 }
 @Test fun listDeleteFailureKeepsRowsAndRetryRemovesOnlyRequestedId()=runTest {
  val db=DatabaseMock(false);val delegate=PlaylistsRepositoryImpl(db)
  val a=delegate.addNewPlaylist("Road","");val b=delegate.addNewPlaylist("Evening","");var fail=true
  val repo=object:PlaylistsRepository by delegate { override suspend fun deletePlaylistById(id:Long){if(fail)error("disk");delegate.deletePlaylistById(id)} }
  val vm=PlaylistsViewModel(repo,TracksRepositoryImpl(DemoNetworkClient(),db),dispatcher);advanceUntilIdle()
  vm.deletePlaylist(a);runCurrent();assertTrue(vm.state.value.deleteError);assertEquals(2,vm.state.value.playlists.size);assertTrue(vm.state.value.deletingIds.isEmpty())
  fail=false;vm.deletePlaylist(a);advanceUntilIdle();assertFalse(vm.state.value.deleteError);assertEquals(listOf(b),vm.state.value.playlists.map{it.id});assertTrue(vm.state.value.deletingIds.isEmpty())
 }
}
