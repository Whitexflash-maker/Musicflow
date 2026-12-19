package com.musicflow.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.musicflow.app.feature.home.HomeScreen
import com.musicflow.app.feature.library.LibraryScreen
import com.musicflow.app.feature.profile.ProfileScreen
import com.musicflow.app.feature.search.SearchScreen

@Composable
fun MusicflowNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = MusicflowDestination.Home.route,
        modifier = modifier,
    ) {
        composable(MusicflowDestination.Home.route) { HomeScreen() }
        composable(MusicflowDestination.Search.route) { SearchScreen() }
        composable(MusicflowDestination.Library.route) { LibraryScreen() }
        composable(MusicflowDestination.Profile.route) { ProfileScreen() }
    }
}
