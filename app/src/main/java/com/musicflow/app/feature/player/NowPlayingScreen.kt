package com.musicflow.app.feature.player

import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.musicflow.app.R
import com.musicflow.app.core.util.formatDuration
import com.musicflow.app.designsystem.component.SongArtwork
import com.musicflow.app.designsystem.component.glass
import com.musicflow.app.designsystem.component.rememberArtworkRequest
import com.musicflow.app.designsystem.theme.MusicflowTheme
import com.musicflow.app.playback.PlaybackState
import com.musicflow.app.playback.QueueItem
import com.musicflow.app.playback.RepeatMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/**
 * Full-screen player with a Player tab and a Queue tab, over a blurred copy of the artwork. It is always dark so white controls stay readable over any artwork.
 * Blur needs Android 12 (API 31) or later; older phones get a plain background.
 */
@Composable
fun NowPlayingScreen(
    viewModel: PlayerViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LightSystemBarIcons()
    MusicflowTheme(darkTheme = true) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            NowPlayingContent(viewModel, onClose, modifier)
        }
    }
}

/** Keeps the status and navigation bar icons white while the dark player is open. */
@Composable
private fun LightSystemBarIcons() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val darkStatusIcons = controller?.isAppearanceLightStatusBars ?: false
        val darkNavigationIcons = controller?.isAppearanceLightNavigationBars ?: false
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = darkStatusIcons
            controller?.isAppearanceLightNavigationBars = darkNavigationIcons
        }
    }
}

private enum class PlayerTab { Player, Queue }

@Composable
private fun NowPlayingContent(
    viewModel: PlayerViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val queue by viewModel.queue.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(PlayerTab.Player) }
    val background = MaterialTheme.colorScheme.background
    val hazeState = remember { HazeState() }
    // The artwork shrinks a little while paused and springs back when playing.
    val artworkScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1f else 0.86f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "artworkScale",
    )

    BackHandler(onBack = onClose)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            // Swipe down closes the player. This also stops taps reaching the screen behind.
            .pointerInput(Unit) {
                var dragged = 0f
                detectVerticalDragGestures(
                    onDragStart = { dragged = 0f },
                    onDragEnd = { if (dragged > 120.dp.toPx()) onClose() },
                ) { _, amount -> dragged += amount }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .background(background),
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && state.artworkUri != null) {
                AsyncImage(
                    model = rememberArtworkRequest(state.artworkUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(80.dp)
                        .alpha(0.8f),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.20f), Color.Black.copy(alpha = 0.70f)),
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                GlassButton(
                    icon = R.drawable.ic_player_down,
                    label = stringResource(R.string.player_close),
                    size = 44.dp,
                    onClick = onClose,
                )
                Text(
                    text = stringResource(
                        if (tab == PlayerTab.Player) R.string.now_playing_title else R.string.player_queue,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                when (tab) {
                    PlayerTab.Player -> Artwork(state.artworkUri, artworkScale)
                    PlayerTab.Queue -> QueueList(queue, state.mediaId, viewModel::playAt)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(hazeState, RoundedCornerShape(36.dp))
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            ) {
                Text(
                    text = state.title.orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = state.artist ?: stringResource(R.string.unknown_artist),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            state.errorMessage?.let { error ->
                Text(
                    text = stringResource(R.string.player_error, error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            SeekBar(state, viewModel::seekTo)
            Spacer(modifier = Modifier.height(12.dp))
            Controls(state, viewModel)
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = 260.dp)
                    .fillMaxWidth()
                    .glass(hazeState, CircleShape)
                    .padding(4.dp),
            ) {
                TabItem(stringResource(R.string.player_tab_player), tab == PlayerTab.Player) {
                    tab = PlayerTab.Player
                }
                TabItem(stringResource(R.string.player_queue), tab == PlayerTab.Queue) {
                    tab = PlayerTab.Queue
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Artwork(artworkUri: String?, scale: Float) {
    // Wide pictures keep their own shape once the black bars are gone, so nothing is cut off.
    var ratio by remember(artworkUri) { mutableStateOf(1f) }
    Box(
        modifier = Modifier
            .aspectRatio(ratio)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(24.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_music_note),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(96.dp),
        )
        AsyncImage(
            model = rememberArtworkRequest(artworkUri),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            onSuccess = { loaded ->
                val picture = loaded.result.drawable
                if (picture.intrinsicWidth > 0 && picture.intrinsicHeight > 0) {
                    ratio = (picture.intrinsicWidth.toFloat() / picture.intrinsicHeight).coerceIn(0.75f, 1.9f)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun QueueList(queue: List<QueueItem>, currentId: String?, onPlay: (Int) -> Unit) {
    val listState = rememberLazyListState()
    // Open the list at the song that is playing.
    LaunchedEffect(queue) {
        val current = queue.indexOfFirst { it.mediaId == currentId }
        if (current >= 0) listState.scrollToItem(current)
    }
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        items(queue, key = { it.index }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onPlay(item.index) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SongArtwork(artworkUri = item.artworkUri, size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (item.mediaId == currentId) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.White
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.artist ?: stringResource(R.string.unknown_artist),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** A thin bar with a round thumb. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeekBar(state: PlaybackState, onSeek: (Long) -> Unit) {
    // While the thumb is being dragged the bar follows the finger; the song is
    // only moved when the finger is lifted.
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val fraction = dragFraction ?: state.progress
    val shownPosition = if (dragFraction != null) {
        (fraction * state.durationMs).toLong()
    } else {
        state.positionMs
    }
    Slider(
        value = fraction,
        onValueChange = { dragFraction = it },
        onValueChangeFinished = {
            dragFraction?.let { onSeek((it * state.durationMs).toLong()) }
            dragFraction = null
        },
        enabled = state.durationMs > 0L,
        thumb = {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(Color.White, CircleShape),
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(8.dp)
                        .background(Color.White),
                )
            }
        },
    )
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = formatDuration(shownPosition),
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.6f),
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = formatDuration(state.durationMs),
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.6f),
        )
    }
}

@Composable
private fun Controls(state: PlaybackState, viewModel: PlayerViewModel) {
    val accent = MaterialTheme.colorScheme.primary
    val idle = Color.White.copy(alpha = 0.6f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassButton(
            icon = R.drawable.ic_player_shuffle,
            label = stringResource(R.string.player_shuffle),
            size = 48.dp,
            onClick = viewModel::toggleShuffle,
            tint = if (state.shuffleEnabled) accent else idle,
            framed = false,
        )
        GlassButton(
            icon = R.drawable.ic_player_previous,
            label = stringResource(R.string.player_previous),
            size = 64.dp,
            onClick = viewModel::skipToPrevious,
        )
        GlassButton(
            icon = if (state.isPlaying) R.drawable.ic_player_pause else R.drawable.ic_player_play,
            label = stringResource(if (state.isPlaying) R.string.player_pause else R.string.player_play),
            size = 80.dp,
            onClick = viewModel::togglePlayPause,
        )
        GlassButton(
            icon = R.drawable.ic_player_next,
            label = stringResource(R.string.player_next),
            size = 64.dp,
            onClick = viewModel::skipToNext,
            enabled = state.hasNext,
        )
        GlassButton(
            icon = if (state.repeatMode == RepeatMode.One) {
                R.drawable.ic_player_repeat_one
            } else {
                R.drawable.ic_player_repeat
            },
            label = stringResource(
                when (state.repeatMode) {
                    RepeatMode.Off -> R.string.player_repeat_off
                    RepeatMode.All -> R.string.player_repeat_all
                    RepeatMode.One -> R.string.player_repeat_one
                },
            ),
            size = 48.dp,
            onClick = viewModel::cycleRepeat,
            tint = if (state.repeatMode == RepeatMode.Off) idle else accent,
            framed = false,
        )
    }
}

/** A round button; [framed] ones get a faint glass disc with a thin rim. */
@Composable
private fun GlassButton(
    icon: Int,
    label: String,
    size: Dp,
    onClick: () -> Unit,
    tint: Color = Color.White,
    framed: Boolean = true,
    enabled: Boolean = true,
) {
    val frame = if (framed) {
        Modifier
            .background(Color.White.copy(alpha = 0.10f), CircleShape)
            .border(0.75.dp, Color.White.copy(alpha = 0.18f), CircleShape)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(frame)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = if (enabled) tint else tint.copy(alpha = 0.3f),
            modifier = Modifier.size(size * 0.45f),
        )
    }
}

@Composable
private fun RowScope.TabItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(44.dp)
            .clip(CircleShape)
            .background(if (selected) Color.White.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}
