package com.powerly.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.powerly.ui.theme.MyColors

/** The widest a screen gets, the same as a bottom sheet. */
val ScreenMaxWidth = 640.dp

/** The widest an alert or an input dialog gets. */
val DialogMaxWidth = 480.dp

private val windowWidth: Dp
    @Composable get() = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }

/** Tablets and wider: the tabs are at the side. */
@Composable
fun isMediumWindow(): Boolean = windowWidth >= 600.dp

/** Desktops: two parts fit beside each other. */
@Composable
fun isWideWindow(): Boolean = windowWidth >= 840.dp

/** Centers a screen in the window, up to [maxWidth] wide. `Dp.Unspecified` fills the window. */
@Composable
fun CenteredScreen(
    modifier: Modifier = Modifier,
    maxWidth: Dp = ScreenMaxWidth,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MyColors.grey200),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxSize(),
            content = content
        )
    }
}
