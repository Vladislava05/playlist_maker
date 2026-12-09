package ru.kater1nart.playlistmaker.ui.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistState
import ru.kater1nart.playlistmaker.ui.ScreenHeader
import ru.kater1nart.playlistmaker.ui.TrackArtwork
import ru.kater1nart.playlistmaker.ui.search.TrackListItem

@Composable fun PlaylistDetailsScreen(state: PlaylistState, navigateBack: () -> Unit, onTrackClick: (Track) -> Unit, deletePlaylist: () -> Unit) {
    val playlist = state.playlist
    var confirming by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.deleted) { if (state.deleted) navigateBack() }
    if (confirming && playlist != null) DeletePlaylistDialog(playlist.name, { confirming = false }) {
        confirming = false
        deletePlaylist()
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth()) {
            Box(Modifier.weight(1f)) { ScreenHeader("", navigateBack) }
            if (playlist != null) IconButton(onClick = { confirming = true }, enabled = !state.deleting && !state.deleted) {
                Icon(Icons.Default.Delete, stringResource(R.string.delete_playlist))
            }
        }
        if (state.deleteError) Text(stringResource(R.string.playlist_delete_error), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
        when {
            state.loading -> CircularProgressIndicator(Modifier.padding(24.dp))
            state.error -> Text(stringResource(R.string.library_error), Modifier.padding(16.dp))
            playlist == null -> Text(stringResource(R.string.playlist_unavailable), Modifier.padding(16.dp))
            else -> LazyColumn(Modifier.fillMaxSize().testTag("playlist_details"), contentPadding = PaddingValues(horizontal = 16.dp)) {
                item {
                    TrackArtwork(playlist.coverImageUri, Modifier.fillMaxWidth().padding(horizontal = 8.dp).aspectRatio(1f),
                        Icons.Default.AddPhotoAlternate, backgroundColor = MaterialTheme.colorScheme.surface, placeholderSize = 80.dp)
                    Text(playlist.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                    if (playlist.description.isNotBlank()) Text(playlist.description, Modifier.padding(bottom = 8.dp))
                    Text(stringResource(R.string.playlist_summary, playlist.durationMinutes, playlist.tracks.size), Modifier.padding(bottom = 16.dp),
                        style = MaterialTheme.typography.bodyMedium)
                }
                if (playlist.tracks.isEmpty()) item { Text(stringResource(R.string.empty_playlist), Modifier.padding(vertical = 16.dp)) }
                else items(playlist.tracks, key = { it.id }) { track -> TrackListItem(track, enabled = !state.deleting && !state.deleted) { onTrackClick(track) } }
            }
        }
    }
}
