package com.powerly.notifications

import org.koin.core.annotation.Single
import kotlin.time.Duration

/** Placeholder. */
@Single(binds = [AppNotifications::class])
internal class WebNotifications : AppNotifications {
    override fun show(title: String, text: String, data: Map<String, String>) = Unit
    override fun schedule(id: Int, delay: Duration, title: String, text: String) = Unit
    override fun cancel(id: Int) = Unit
    override fun clear() = Unit
}
