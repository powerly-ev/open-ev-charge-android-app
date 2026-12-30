package com.powerly.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter

/** Plays the GIF in [bytes] once, then stays on its last frame. Empty while [bytes] is null. */
@Composable
expect fun rememberGifPainter(bytes: ByteArray?): Painter
