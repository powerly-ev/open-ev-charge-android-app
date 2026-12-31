@file:OptIn(ExperimentalWasmJsInterop::class)

package com.powerly.ui.util

import androidx.compose.runtime.Composable

@Composable
actual fun rememberAppActions(): AppActions = WebAppActions

private object WebAppActions : AppActions {
    /** Copies the text in browsers without a share sheet. */
    override fun share(text: String, subject: String) = shareText(text, subject)

    override fun copy(text: String, label: String) = copyText(text)

    override val close: (() -> Unit)? = null
}

private fun shareText(text: String, title: String): Unit = js(
    """{
        if (navigator.share) navigator.share({ title: title, text: text }).catch(function () {});
        else if (navigator.clipboard) navigator.clipboard.writeText(text).catch(function () {});
    }"""
)

private fun copyText(text: String): Unit = js(
    "{ if (navigator.clipboard) navigator.clipboard.writeText(text).catch(function () {}); }"
)
