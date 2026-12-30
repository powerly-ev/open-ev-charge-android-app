package com.powerly.notifications

import org.koin.core.module.Module
import kotlin.time.Duration

/** The notifications the app shows itself. Tapping one opens the app. Does nothing on web. */
interface AppNotifications {

    /** Shows the notification now. Tapping it passes [data] to the app, as a push message does. */
    fun show(title: String, text: String, data: Map<String, String> = emptyMap())

    /** Shows the notification after [delay], also when the app is closed. Replaces the one with the same [id]. */
    fun schedule(id: Int, delay: Duration, title: String, text: String)

    /** Cancels a scheduled notification. */
    fun cancel(id: Int)

    /** Dismisses all shown notifications. */
    fun clear()
}

/** Provides [AppNotifications]. Needs the `Context` on Android. */
expect val notificationsModule: Module
