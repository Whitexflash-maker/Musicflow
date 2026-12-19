package com.musicflow.app.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.musicflow.app.R
import com.musicflow.app.designsystem.component.FeaturePlaceholder

@Composable
fun SearchScreen() {
    FeaturePlaceholder(
        title = stringResource(R.string.nav_search),
        message = stringResource(R.string.search_message),
    )
}
