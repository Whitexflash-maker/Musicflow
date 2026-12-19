package com.musicflow.app.feature.library

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.musicflow.app.R
import com.musicflow.app.designsystem.component.FeaturePlaceholder

@Composable
fun LibraryScreen() {
    FeaturePlaceholder(
        title = stringResource(R.string.nav_library),
        message = stringResource(R.string.library_message),
    )
}
