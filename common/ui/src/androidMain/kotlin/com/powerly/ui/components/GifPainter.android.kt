package com.powerly.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import coil3.ImageLoader
import coil3.compose.rememberAsyncImagePainter
import coil3.gif.GifDecoder
import coil3.gif.repeatCount
import coil3.request.ImageRequest
import coil3.size.Size

@Composable
actual fun rememberGifPainter(bytes: ByteArray?): Painter {
    val context = LocalContext.current
    val imageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(GifDecoder.Factory()) }
            .build()
    }
    val model = remember(context, bytes) {
        ImageRequest.Builder(context)
            .repeatCount(0)
            .size(Size.ORIGINAL)
            .data(bytes)
            .build()
    }
    return rememberAsyncImagePainter(model = model, imageLoader = imageLoader)
}
