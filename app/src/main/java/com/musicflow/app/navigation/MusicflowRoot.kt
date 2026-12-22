package com.musicflow.app.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.musicflow.app.designsystem.component.LocalContentBottomInset
import com.musicflow.app.feature.player.MiniPlayer
import com.musicflow.app.feature.player.NowPlayingScreen
import com.musicflow.app.feature.player.PlayerViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/**
 * App shell. The selected tab's screen fills the whole window; the mini player and the bottom
 * navigation float over it as frosted glass, blurring whatever scrolls underneath. Tapping the
 * mini player slides the full Now Playing screen over everything.
 */
@Composable
fun MusicflowRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val playerViewModel: PlayerViewModel = hiltViewModel()
    val playbackState by playerViewModel.state.collectAsStateWithLifecycle()
    var showPlayer by rememberSaveable { mutableStateOf(false) }

    // The glass bars blur what is drawn inside the hazeSource box below.
    val hazeState = remember { HazeState() }
    // Height of the floating bars, so lists can leave room for them at the end.
    var floatingBarsHeightPx by remember { mutableIntStateOf(0) }
    val bottomInset = with(LocalDensity.current) { floatingBarsHeightPx.toDp() }

    // Nothing is loaded any more (or the app was restored without a song): close the player.
    LaunchedEffect(playbackState.hasMedia) {
        if (!playbackState.hasMedia) showPlayer = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .background(MaterialTheme.colorScheme.background),
        ) {
            CompositionLocalProvider(LocalContentBottomInset provides bottomInset) {
                MusicflowNavHost(
                    navController = navController,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { floatingBarsHeightPx = it.height }
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            MiniPlayer(
                viewModel = playerViewModel,
                onOpen = { showPlayer = true },
                hazeState = hazeState,
            )
            MusicflowBottomBar(
                currentRoute = currentRoute,
                onNavigate = { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                hazeState = hazeState,
            )
        }

        AnimatedVisibility(
            visible = showPlayer && playbackState.hasMedia,
            enter = slideInVertically { fullHeight -> fullHeight },
            exit = slideOutVertically { fullHeight -> fullHeight },
        ) {
            NowPlayingScreen(
                viewModel = playerViewModel,
                onClose = { showPlayer = false },
            )
        }
    }
}
