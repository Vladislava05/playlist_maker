package ru.kater1nart.playlistmaker.ui.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kater1nart.playlistmaker.presentation.details.TrackDetailsViewModel
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistsState
import ru.kater1nart.playlistmaker.ui.playlists.PlaylistChoices
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.ui.ScreenHeader
import ru.kater1nart.playlistmaker.ui.TrackArtwork

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun DetailsScreen(viewModel: TrackDetailsViewModel, playlists: PlaylistsState, navigateBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val track = state.track
    var showPlaylists by rememberSaveable { mutableStateOf(false) }
    var handledAddition by rememberSaveable { mutableLongStateOf(state.additionVersion) }
    LaunchedEffect(state.additionVersion) {
        if (state.additionVersion != handledAddition) {
            handledAddition = state.additionVersion
            if (state.additionVersion > 0) showPlaylists = false
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).testTag("track_details"), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenHeader(stringResource(R.string.details), navigateBack)
        Spacer(Modifier.height(32.dp))
        TrackArtwork(track.image, Modifier.size(280.dp), placeholderSize = 80.dp)
        Text(track.trackName, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
        Text(track.artistName, fontSize = 16.sp)
        Text(track.trackTime, fontSize = 16.sp, modifier = Modifier.padding(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            IconButton(onClick = viewModel::toggleFavorite, enabled = !state.loading && !state.busy) {
                Icon(if (track.favorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    stringResource(if (track.favorite) R.string.remove_favorite else R.string.add_favorite),
                    tint = if (track.favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = { showPlaylists = true }, enabled = !state.loading && !state.busy) {
                Icon(Icons.AutoMirrored.Filled.PlaylistAdd, stringResource(R.string.add_to_playlist))
            }
        }
        if (state.loading || state.busy) CircularProgressIndicator(Modifier.padding(8.dp).size(24.dp))
        if (state.error) Text(stringResource(R.string.library_error), color = MaterialTheme.colorScheme.error)
        state.addedPlaylistName?.let { name ->
            Text(stringResource(if (state.alreadyAdded) R.string.track_already_added else R.string.track_added, name),
                modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
        }
    }
    if (showPlaylists) {
        ModalBottomSheet(onDismissRequest = { showPlaylists = false }, modifier = Modifier.testTag("playlist_sheet")) {
            Text(stringResource(R.string.choose_playlist), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
            PlaylistChoices(playlists, enabled = !state.busy, onClick = viewModel::addToPlaylist)
            Spacer(Modifier.height(24.dp))
        }
    }

}
