package ru.kater1nart.playlistmaker
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.UUID
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import ru.kater1nart.playlistmaker.data.preferences.SearchHistoryPreferences
class SearchHistoryPersistenceTest {
 private fun file()=File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,"history-${UUID.randomUUID()}.preferences_pb")
 private fun create(file:File,scope:CoroutineScope)=SearchHistoryPreferences(PreferenceDataStoreFactory.create(scope=scope,produceFile={file}))
 private suspend fun withStore(block:suspend (SearchHistoryPreferences)->Unit) {
  val file=file();val scope=CoroutineScope(SupervisorJob()+Dispatchers.IO)
  try {block(create(file,scope))}finally{scope.coroutineContext[Job]!!.cancelAndJoin();file.delete()}
 }
 @Test fun historyIsBoundedUniqueNewestFirstAndSurvivesReopening()=runBlocking {
  val file=file();var scope=CoroutineScope(SupervisorJob()+Dispatchers.IO)
  try {
   var store=create(file,scope)
   assertTrue(store.getEntries().isEmpty())
   for(i in 1..12)store.addEntry("query$i")
   store.addEntry("query5")
   val expected=listOf("query5","query12","query11","query10","query9","query8","query7","query6","query4","query3")
   assertEquals(expected,store.getEntries())
   scope.coroutineContext[Job]!!.cancelAndJoin();scope=CoroutineScope(SupervisorJob()+Dispatchers.IO)
   store=create(file,scope);assertEquals(expected,store.getEntries())
  }finally{scope.coroutineContext[Job]!!.cancelAndJoin();file.delete()}
 }
 @Test fun blankQueriesIgnoredAndCommasUnicodeAndNewlinesRemainIntact()=runBlocking {withStore {store ->
  store.addEntry("");store.addEntry("   ");assertTrue(store.getEntries().isEmpty())
  store.addEntry("Queen, live");store.addEntry("Битлз & друзья");store.addEntry("line1\nline2")
  assertEquals(listOf("line1\nline2","Битлз & друзья","Queen, live"),store.getEntries())
 }}
 @Test fun concurrentAddsDoNotLoseDistinctEntries()=runBlocking {withStore {store ->
  coroutineScope{(1..10).map{i->launch(Dispatchers.IO){store.addEntry("q$i")}}.joinAll()}
  assertEquals((1..10).map{"q$it"}.toSet(),store.getEntries().toSet())
  assertEquals(10,store.getEntries().size)
 }}
}
