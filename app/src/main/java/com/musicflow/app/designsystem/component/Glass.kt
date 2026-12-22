package com.musicflow.app.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Space that scrolling screens should leave at the bottom, because the floating mini player and
 * navigation bar sit on top of the content. Lists use it as their bottom content padding so the
 * last item can still be reached, while earlier items scroll behind the glass.
 */
val LocalContentBottomInset = compositionLocalOf { 0.dp }

/**
 * Frosted-glass surface: blurs whatever is drawn behind it (the content marked with
 * `hazeSource(state)`), adds a light tint and a thin bright rim.
 *
 * The blur needs Android 12 (API 31) or later. On older phones Haze skips the blur and this
 * draws a mostly solid colour instead, which also keeps entry-level devices light.
 */
@Composable
fun Modifier.glass(state: HazeState, shape: Shape): Modifier {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.background.luminance() < 0.5f
    val tint = Color.White.copy(alpha = if (isDark) 0.08f else 0.40f)
    val rim = Color.White.copy(alpha = if (isDark) 0.16f else 0.55f)
    val background = colors.background
    val fallback = colors.surfaceContainerHigh.copy(alpha = 0.94f)

    return this
        .clip(shape)
        .hazeEffect(state = state) {
            blurRadius = 24.dp
            backgroundColor = background
            tints = listOf(HazeTint(tint))
            fallbackTint = HazeTint(fallback)
            noiseFactor = 0.04f
        }
        .border(width = 0.75.dp, color = rim, shape = shape)
}
