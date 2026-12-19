package com.musicflow.app.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.musicflow.app.R
import com.musicflow.app.designsystem.component.FeaturePlaceholder

@Composable
fun HomeScreen() {
    FeaturePlaceholder(
        title = stringResource(R.string.nav_home),
        message = stringResource(R.string.home_message),
    )
}
