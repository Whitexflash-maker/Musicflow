package com.musicflow.app.feature.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musicflow.app.R
import com.musicflow.app.designsystem.component.SongArtwork
import com.musicflow.app.designsystem.component.glass
import dev.chrisbanes.haze.HazeState

/** Compact player shown above the bottom navigation while a song is loaded. */
@Composable
fun MiniPlayer(
    viewModel: PlayerViewModel,
    onOpen: () -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val shape = RoundedCornerShape(28.dp)

    AnimatedVisibility(visible = state.hasMedia, modifier = modifier) {
        Surface(
            onClick = onOpen,
            color = Color.Transparent,
            // A transparent surface has no matching content colour, so the icons came out black.
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = shape,
            // The gap below the mini player is outside the glass, and only exists while it is shown.
            modifier = Modifier
                .padding(bottom = 8.dp)
                .glass(hazeState, shape),
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp, top = 8.dp, end = 4.dp),
                ) {
                    SongArtwork(artworkUri = state.artworkUri, size = 48.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = state.title.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val error = state.errorMessage
                        Text(
                            text = if (error != null) {
                                stringResource(R.string.player_error, error)
                            } else {
                                state.artist ?: stringResource(R.string.unknown_artist)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (error != null) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = viewModel::skipToPrevious) {
                        Icon(
                            painter = painterResource(R.drawable.ic_player_previous),
                            contentDescription = stringResource(R.string.player_previous),
                        )
                    }
                    IconButton(onClick = viewModel::togglePlayPause) {
                        Icon(
                            painter = painterResource(
                                if (state.isPlaying) R.drawable.ic_player_pause else R.drawable.ic_player_play,
                            ),
                            contentDescription = stringResource(
                                if (state.isPlaying) R.string.player_pause else R.string.player_play,
                            ),
                        )
                    }
                    IconButton(onClick = viewModel::skipToNext, enabled = state.hasNext) {
                        Icon(
                            painter = painterResource(R.drawable.ic_player_next),
                            contentDescription = stringResource(R.string.player_next),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(state.progress.coerceIn(0f, 1f))
                            .height(3.dp)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}
