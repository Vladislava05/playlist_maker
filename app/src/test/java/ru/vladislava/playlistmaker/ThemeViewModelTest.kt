package ru.kater1nart.playlistmaker
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import ru.kater1nart.playlistmaker.domain.api.ThemeRepository
import ru.kater1nart.playlistmaker.presentation.settings.ThemeViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class ThemeViewModelTest {
    private val dispatcher=StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun cleanup() { Dispatchers.resetMain() }
    @Test fun successfulWriteAppliesThemeAfterInitialReadFailure()=runTest(dispatcher) {
        val repo=object:ThemeRepository {
            override val darkTheme=flow<Boolean> { throw java.io.IOException("Read failed") }
            override suspend fun setDarkTheme(enabled:Boolean) {}
        }
        val vm=ThemeViewModel(repo,dispatcher);advanceUntilIdle()
        assertTrue(vm.state.value.error)
        vm.setDarkTheme(true);advanceUntilIdle()
        assertTrue(vm.state.value.darkTheme);assertFalse(vm.state.value.error);assertFalse(vm.state.value.saving)
    }
    @Test fun failedWriteKeepsCurrentThemeAndCanBeRetried()=runTest(dispatcher) {
        val stored=MutableStateFlow(false)
        var fail=true
        val repo=object:ThemeRepository {
            override val darkTheme=stored
            override suspend fun setDarkTheme(enabled:Boolean) {
                if(fail) throw java.io.IOException("Write failed")
                stored.value=enabled
            }
        }
        val vm=ThemeViewModel(repo,dispatcher);advanceUntilIdle()
        vm.setDarkTheme(true);advanceUntilIdle()
        assertFalse(vm.state.value.darkTheme);assertTrue(vm.state.value.error);assertFalse(vm.state.value.saving)
        fail=false;vm.setDarkTheme(true);advanceUntilIdle()
        assertTrue(vm.state.value.darkTheme);assertFalse(vm.state.value.error)
    }
}
