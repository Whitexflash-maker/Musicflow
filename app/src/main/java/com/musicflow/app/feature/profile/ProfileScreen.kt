package com.musicflow.app.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.musicflow.app.R
import com.musicflow.app.designsystem.component.FeaturePlaceholder

@Composable
fun ProfileScreen() {
    FeaturePlaceholder(
        title = stringResource(R.string.nav_profile),
        message = stringResource(R.string.profile_message),
    )
}
