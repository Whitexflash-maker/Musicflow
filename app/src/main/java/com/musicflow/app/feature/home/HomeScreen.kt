package com.musicflow.app.feature.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musicflow.app.R
import com.musicflow.app.designsystem.component.LocalContentBottomInset
import com.musicflow.app.designsystem.component.SongArtwork
import com.musicflow.app.domain.model.Song

private val homeAudioPermission: String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

private fun hasHomeAudioPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, homeAudioPermission) == PackageManager.PERMISSION_GRANTED

@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    // Reload when the user returns to the app, e.g. after granting access in the Library tab.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (hasHomeAudioPermission(context)) viewModel.load()
    }

    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val recentIds by viewModel.recentIds.collectAsStateWithLifecycle()
    val currentMediaId by viewModel.currentMediaId.collectAsStateWithLifecycle()
    var selectedArtist by rememberSaveable { mutableStateOf<String?>(null) }

    if (songs.isEmpty()) {
        EmptyHome()
        return
    }

    // The artists with the most songs on this phone.
    val artists = remember(songs) {
        songs.mapNotNull { it.artist }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(10)
            .map { it.key }
    }
    val artist = selectedArtist?.takeIf { it in artists }
    val shown = remember(songs, artist) {
        if (artist == null) songs else songs.filter { it.artist == artist }
    }
    val quickPicks = remember(shown) { shown.shuffled().take(12) }
    val recentlyPlayed = remember(shown, recentIds) {
        val byId = shown.associateBy { it.id.toString() }
        recentIds.mapNotNull { byId[it] }
    }
    val recentlyAdded = remember(shown) { shown.sortedByDescending { it.dateAddedSec }.take(10) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = LocalContentBottomInset.current),
    ) {
        item { Header(onOpenProfile) }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 20.dp),
            ) {
                item { Chip("All", selected = artist == null) { selectedArtist = null } }
                items(artists) { name ->
                    Chip(name, selected = artist == name) {
                        selectedArtist = if (artist == name) null else name
                    }
                }
            }
        }

        item { SectionTitle("Quick picks") }
        item {
            val pages = quickPicks.chunked(4)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                itemsIndexed(pages) { pageIndex, page ->
                    Column(modifier = Modifier.fillParentMaxWidth(0.9f)) {
                        page.forEachIndexed { row, song ->
                            SongRow(
                                song = song,
                                isCurrent = song.id.toString() == currentMediaId,
                                onClick = { viewModel.play(quickPicks, pageIndex * 4 + row) },
                            )
                        }
                    }
                }
            }
        }

        if (recentlyPlayed.isNotEmpty()) {
            item { SectionTitle("Listen again") }
            item { TileRow(recentlyPlayed, currentMediaId, viewModel::play) }
        }

        item { SectionTitle("Recently added") }
        item { TileRow(recentlyAdded, currentMediaId, viewModel::play) }

        item {
            Text(
                text = "${songs.size} songs on this device",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Composable
private fun Header(onOpenProfile: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 20.dp, end = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.45f
                        scaleY = 1.45f
                    },
            )
        }
        Text(
            text = "MUSICFLOW",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Light,
            letterSpacing = 3.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onOpenProfile),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_nav_profile),
                contentDescription = stringResource(R.string.nav_profile),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = if (selected) colors.background else colors.onSurface,
        maxLines = 1,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) colors.onSurface else colors.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 16.dp, top = 28.dp, end = 16.dp, bottom = 12.dp),
    )
}

@Composable
private fun SongRow(song: Song, isCurrent: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
    ) {
        SongArtwork(artworkUri = song.artworkUri, size = 56.dp)
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) colors.primary else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artist ?: stringResource(R.string.unknown_artist),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TileRow(
    songs: List<Song>,
    currentMediaId: String?,
    onPlay: (List<Song>, Int) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
            val colors = MaterialTheme.colorScheme
            Column(
                modifier = Modifier
                    .width(156.dp)
                    .clickable { onPlay(songs, index) },
            ) {
                SongArtwork(artworkUri = song.artworkUri, size = 156.dp)
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (song.id.toString() == currentMediaId) colors.primary else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = song.artist ?: stringResource(R.string.unknown_artist),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun EmptyHome() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.nav_home),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.padding(6.dp))
        Text(
            text = "Allow music access in the Library tab, and your songs will show up here.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}