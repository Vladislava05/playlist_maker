package ru.kater1nart.playlistmaker.ui.search

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.History
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kater1nart.playlistmaker.domain.model.Track
import ru.kater1nart.playlistmaker.presentation.search.SearchViewModel
import ru.kater1nart.playlistmaker.presentation.search.SearchState
import ru.kater1nart.playlistmaker.presentation.search.SearchError
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.kater1nart.playlistmaker.R
import ru.kater1nart.playlistmaker.ui.ScreenHeader
import ru.kater1nart.playlistmaker.ui.TrackArtwork

@Composable fun SearchScreen(viewModel: SearchViewModel, navigateToDetailScreen: (Track) -> Unit, navigateBack: () -> Unit) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val state by viewModel.searchScreenState.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val history by viewModel.history.collectAsStateWithLifecycle()
    var isFocused by remember { mutableStateOf(false) }
    DisposableEffect(viewModel) {
        viewModel.onScreenEntered()
        onDispose { viewModel.onScreenLeft() }
    }
    LaunchedEffect(state) {
        if (state is SearchState.Success) focus.clearFocus()
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.search), navigateBack)
        SearchField(query, viewModel::onQueryChange, { focus.clearFocus(); viewModel.clearSearch() }, {
            viewModel.searchTracks(query)
            focus.clearFocus()
        }, onFocusChange = { isFocused = it })
        if (isFocused && query.isEmpty() && history.isNotEmpty()) {
            HistoryRequests(history, viewModel::onQueryChange)
        }
        SearchResults(state, navigateToDetailScreen) { viewModel.searchTracks(query) }
    }
}

@Composable private fun SearchResults(state: SearchState, onTrackClick: (Track) -> Unit, retry: () -> Unit) {
    when (state) {
        SearchState.Initial -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.search_initial), textAlign = TextAlign.Center)
        }
        SearchState.Searching -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val loading = stringResource(R.string.search_loading)
            CircularProgressIndicator(Modifier.semantics { contentDescription = loading }.testTag("search_loading"))
        }
        is SearchState.Success -> LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            items(state.foundList, key = { it.id }) { track -> TrackListItem(track) { onTrackClick(track) } }
        }
        is SearchState.Fail -> Column(Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(80.dp))
            Spacer(Modifier.height(16.dp))
            Text(stringResource(if (state.error == SearchError.EMPTY) R.string.no_tracks else R.string.search_failed),
                fontSize = 19.sp, textAlign = TextAlign.Center)
            if (state.error == SearchError.UNAVAILABLE) {
                Text(stringResource(R.string.check_connection), textAlign = TextAlign.Center)
                Button(onClick = retry, modifier = Modifier.padding(top = 24.dp)) { Text(stringResource(R.string.retry_search)) }
            }
        }
    }
}

@Composable fun TrackListItem(track: Track, onLongClick: (() -> Unit)? = null, enabled: Boolean = true, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).combinedClickable(enabled = enabled, onClick = onClick, onLongClick = onLongClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        TrackArtwork(track.image)
        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
            Text(track.trackName, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(stringResource(R.string.track_subtitle, track.artistName, track.trackTime),
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable fun HistoryRequests(historyList: List<String>, onClick: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 200.dp).padding(horizontal = 16.dp).testTag("search_history")) {
        items(historyList, key = { it }) { query ->
            Row(Modifier.fillMaxWidth().clickable { onClick(query) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, null)
                Spacer(Modifier.width(8.dp))
                Text(query)
            }
        }
    }
}

@Composable fun SearchField(query: String, onQueryChange: (String) -> Unit, onClear: () -> Unit, onSearch: () -> Unit,
    onFocusChange: (Boolean) -> Unit = {}) {
    BasicTextField(value = query, onValueChange = onQueryChange, singleLine = true,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth()
            .heightIn(min = 48.dp).background(Color(0xFFE6E8EB), RoundedCornerShape(8.dp))
            .onFocusChanged { onFocusChange(it.isFocused) }.testTag("search_query"),
        textStyle = TextStyle(fontSize = 16.sp, color = Color(0xFF1A1B22)),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { onSearch() }),
        decorationBox = { innerTextField ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onSearch) {
                    Icon(Icons.Default.Search, stringResource(R.string.start_search), tint = Color(0xFF757575))
                }
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text(stringResource(R.string.search), fontSize = 16.sp, color = Color(0xFF757575))
                    innerTextField()
                }
                if (query.isNotEmpty()) IconButton(onClick = onClear) {
                    Icon(Icons.Default.Clear, stringResource(R.string.clear_search), tint = Color(0xFF757575))
                } else Spacer(Modifier.width(16.dp))
            }
        })
}
