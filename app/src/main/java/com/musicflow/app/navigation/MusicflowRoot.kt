package com.musicflow.app.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.musicflow.app.feature.player.MiniPlayer
import com.musicflow.app.feature.player.PlayerViewModel

/** App shell: the selected tab's screen, with the mini player and bottom navigation below it. */
@Composable
fun MusicflowRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val playerViewModel: PlayerViewModel = hiltViewModel()

    Scaffold(
        bottomBar = {
            Column {
                MiniPlayer(viewModel = playerViewModel)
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
                )
            }
        },
    ) { innerPadding ->
        MusicflowNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
