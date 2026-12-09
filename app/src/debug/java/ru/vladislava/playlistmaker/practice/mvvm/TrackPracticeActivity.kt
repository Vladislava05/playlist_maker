package ru.kater1nart.playlistmaker.practice.mvvm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.kater1nart.playlistmaker.domain.api.TracksRepository
import org.koin.android.ext.android.getKoin

class TrackPracticeViewModel(val trackId: String, val repository: TracksRepository) : ViewModel() {
    var cleared = false
        private set
    override fun onCleared() { cleared = true }
    companion object {
        fun factory(trackId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                TrackPracticeViewModel(trackId, app.getKoin().get())
            }
        }
    }
}
class TrackPracticeActivity : ComponentActivity() {
    val viewModel by viewModels<TrackPracticeViewModel> { TrackPracticeViewModel.factory("123") }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Text(viewModel.trackId) }
    }
}
