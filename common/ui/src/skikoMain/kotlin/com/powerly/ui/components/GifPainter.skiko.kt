package com.powerly.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.delay
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Codec
import org.jetbrains.skia.Data
import org.jetbrains.skia.Image
import kotlin.time.Duration.Companion.milliseconds

@Composable
actual fun rememberGifPainter(bytes: ByteArray?): Painter {
    var frame by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(bytes) {
        if (bytes == null) return@LaunchedEffect
        val codec = Codec.makeFromData(Data.makeFromBytes(bytes))
        val bitmap = Bitmap().apply { allocPixels(codec.imageInfo) }
        val durations = codec.framesInfo.map { it.duration.toLong() }
        for (index in 0 until codec.frameCount) {
            codec.readPixels(bitmap, index)
            frame = Image.makeFromBitmap(bitmap).toComposeImageBitmap()
            delay(durations.getOrElse(index) { 0L }.milliseconds)
        }
    }

    return remember(frame) {
        frame?.let { BitmapPainter(it) } ?: ColorPainter(Color.Transparent)
    }
}
