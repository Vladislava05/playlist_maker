package ru.kater1nart.playlistmaker.presentation.settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import ru.kater1nart.playlistmaker.domain.api.ThemeRepository

data class ThemeState(val darkTheme: Boolean=false,val ready: Boolean=false,val saving: Boolean=false,val error: Boolean=false)
class ThemeViewModel(private val repository: ThemeRepository,private val dispatcher: CoroutineDispatcher=Dispatchers.IO):ViewModel() {
    private val mutableState=MutableStateFlow(ThemeState())
    val state=mutableState.asStateFlow()
    init {
        viewModelScope.launch {
            repository.darkTheme.flowOn(dispatcher)
                .catch { mutableState.value=mutableState.value.copy(ready=true,error=true) }
                .collect { mutableState.value=mutableState.value.copy(darkTheme=it,ready=true) }
        }
    }
    fun setDarkTheme(enabled: Boolean) {
        if(!state.value.ready || state.value.saving) return
        mutableState.value=state.value.copy(saving=true,error=false)
        viewModelScope.launch {
            try {
                withContext(dispatcher) { repository.setDarkTheme(enabled) }
                mutableState.value=state.value.copy(darkTheme=enabled,saving=false)
            } catch(cancelled: CancellationException) { throw cancelled }
            catch(_:Exception) { mutableState.value=state.value.copy(saving=false,error=true) }
        }
    }
}
