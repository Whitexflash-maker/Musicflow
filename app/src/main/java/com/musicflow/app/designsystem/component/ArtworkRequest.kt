package com.musicflow.app.designsystem.component

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest
import coil.size.Size
import coil.transform.Transformation
import com.musicflow.app.core.util.blackBarSize

/** Album art with the black bars (common in downloaded video thumbnails) cut off. */
@Composable
fun rememberArtworkRequest(artworkUri: String?): ImageRequest {
    val context = LocalContext.current
    return remember(context, artworkUri) {
        ImageRequest.Builder(context)
            .data(artworkUri)
            .transformations(TrimBlackBars)
            .build()
    }
}

private object TrimBlackBars : Transformation {
    override val cacheKey = "trim-black-bars-v1"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val top = blackBarSize(input.height) { y ->
            isBlack(input.width) { x -> input.getPixel(x, y) }
        }
        val side = blackBarSize(input.width) { x ->
            isBlack(input.height) { y -> input.getPixel(x, y) }
        }
        if (top == 0 && side == 0) return input
        return Bitmap.createBitmap(input, side, top, input.width - 2 * side, input.height - 2 * top)
    }

    /** Checks up to about 64 pixels along a line; nearly all of them must be near black. */
    private fun isBlack(length: Int, pixel: (Int) -> Int): Boolean {
        val step = maxOf(1, length / 64)
        var total = 0
        var dark = 0
        for (i in 0 until length step step) {
            val color = pixel(i)
            total++
            if (Color.red(color) < 24 && Color.green(color) < 24 && Color.blue(color) < 24) dark++
        }
        return dark >= total * 0.98f
    }
}
