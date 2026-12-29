package com.powerly.ui.util

import androidx.compose.runtime.Composable

/** What a screen asks the system to do. */
interface AppActions {
    /** Opens the share sheet. [subject] is the title, where the system shows one. */
    fun share(text: String, subject: String)

    /** Copies [text] to the clipboard. [label] describes it on Android. */
    fun copy(text: String, label: String)

    /** Closes the app. Null on iOS and web, where an app can't close itself. */
    val close: (() -> Unit)?
}

@Composable
expect fun rememberAppActions(): AppActions
