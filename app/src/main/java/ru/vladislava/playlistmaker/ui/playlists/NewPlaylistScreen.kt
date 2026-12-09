package ru.kater1nart.playlistmaker.ui.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import ru.kater1nart.playlistmaker.ui.TrackArtwork
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.presentation.playlists.NewPlaylistViewModel
import ru.kater1nart.playlistmaker.ui.ScreenHeader

@Composable fun NewPlaylistScreen(viewModel: NewPlaylistViewModel, navigateBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> viewModel.selectCover(uri?.toString()) }
    val busy = state.saving || state.importingCover
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(state.savedId) { if (state.savedId != null) navigateBack() }
    Column(Modifier.fillMaxSize().imePadding()) {
        ScreenHeader(stringResource(R.string.new_playlist), navigateBack)
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            val coverLabel = stringResource(R.string.select_cover)
            Box(Modifier.align(Alignment.CenterHorizontally).size(205.dp)
                .semantics { contentDescription = coverLabel }
                .clickable(enabled = !busy) { picker.launch("image/*") }) {
                TrackArtwork(state.coverImageUri, Modifier.fillMaxSize(), Icons.Default.AddPhotoAlternate, placeholderSize = 80.dp)
                if (state.importingCover) CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            if (state.coverError) Text(stringResource(R.string.cover_import_error), color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.playlist_name)) },
                singleLine = true, enabled = !busy,
                modifier = Modifier.fillMaxWidth().testTag("playlist_name"))
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(description, { description = it }, label = { Text(stringResource(R.string.playlist_description)) },
                minLines = 3, enabled = !busy,
                modifier = Modifier.fillMaxWidth().testTag("playlist_description"))
            if (state.error) Text(stringResource(R.string.save_playlist_error), color = MaterialTheme.colorScheme.error)
        }
        Button(onClick = { viewModel.save(name, description) }, enabled = name.isNotBlank() && !busy,
            modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(stringResource(if (state.saving) R.string.saving else R.string.save))
        }
    }
}
