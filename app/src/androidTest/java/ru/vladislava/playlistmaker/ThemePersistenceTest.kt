package ru.kater1nart.playlistmaker
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Test
import org.junit.Assert.*
import ru.kater1nart.playlistmaker.data.preferences.ThemePreferences
class ThemePersistenceTest {
    @Test fun defaultLightAndBothChoicesSurviveReopeningStore()=runBlocking {
        val file=File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir,"theme-${UUID.randomUUID()}.preferences_pb")
        var scope=CoroutineScope(SupervisorJob()+Dispatchers.IO)
        fun create()=ThemePreferences(PreferenceDataStoreFactory.create(scope=scope,produceFile={file}))
        try {
            var preferences=create()
            assertFalse(preferences.darkTheme.first())
            preferences.setDarkTheme(true)
            scope.coroutineContext.job.cancelAndJoin();scope=CoroutineScope(SupervisorJob()+Dispatchers.IO)
            preferences=create();assertTrue(preferences.darkTheme.first())
            preferences.setDarkTheme(false)
            scope.coroutineContext.job.cancelAndJoin();scope=CoroutineScope(SupervisorJob()+Dispatchers.IO)
            assertFalse(create().darkTheme.first())
        } finally { scope.coroutineContext.job.cancelAndJoin();file.delete() }
    }
}
