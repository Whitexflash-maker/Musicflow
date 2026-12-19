package com.musicflow.app.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.musicflow.app.R

/** The four top-level destinations shown in the bottom navigation bar, in display order. */
enum class MusicflowDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    Home("home", R.string.nav_home, R.drawable.ic_nav_home),
    Search("search", R.string.nav_search, R.drawable.ic_nav_search),
    Library("library", R.string.nav_library, R.drawable.ic_nav_library),
    Profile("profile", R.string.nav_profile, R.drawable.ic_nav_profile),
}
