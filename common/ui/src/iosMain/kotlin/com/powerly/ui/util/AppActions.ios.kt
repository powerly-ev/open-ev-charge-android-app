@file:OptIn(ExperimentalForeignApi::class)

package com.powerly.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.UIKit.*

@Composable
actual fun rememberAppActions(): AppActions {
    val controller = LocalUIViewController.current
    return remember(controller) { IosAppActions(controller) }
}

private class IosAppActions(private val controller: UIViewController) : AppActions {
    override fun share(text: String, subject: String) {
        val sheet = UIActivityViewController(
            activityItems = listOf(text),
            applicationActivities = null
        )
        // iPad shows the sheet as a popover, which needs an anchor
        sheet.popoverPresentationController?.let { popover ->
            popover.sourceView = controller.view
            popover.sourceRect = controller.view.bounds.useContents {
                CGRectMake(size.width / 2, size.height / 2, 0.0, 0.0)
            }
        }
        controller.presentViewController(sheet, animated = true, completion = null)
    }

    override fun copy(text: String, label: String) {
        UIPasteboard.generalPasteboard.string = text
    }

    override val close: (() -> Unit)? = null
}
