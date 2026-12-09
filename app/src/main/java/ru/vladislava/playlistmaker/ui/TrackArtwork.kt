package ru.kater1nart.playlistmaker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage

@Composable fun TrackArtwork(image: String?, modifier: Modifier = Modifier.size(48.dp),
    placeholder: ImageVector = Icons.Default.MusicNote,
    backgroundColor: Color = Color(0xFFE6E8EB), placeholderSize: Dp = 32.dp) {
    var loaded by remember(image) { mutableStateOf(false) }
    Box(modifier.clip(RoundedCornerShape(8.dp)).background(backgroundColor), contentAlignment = Alignment.Center) {
        if (!loaded) Icon(placeholder, null, tint = Color(0xFFAEAFB4),
            modifier = Modifier.size(placeholderSize).testTag("artwork_placeholder"))
        AsyncImage(model = image?.takeIf { it.isNotBlank() }, contentDescription = null,
            modifier = Modifier.matchParentSize().testTag(if (loaded) "artwork_loaded" else "artwork_loading"),
            contentScale = ContentScale.Crop, onLoading = { loaded = false }, onSuccess = { loaded = true }, onError = { loaded = false })
    }
}
