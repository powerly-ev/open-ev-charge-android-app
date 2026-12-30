package com.powerly.notifications

import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.time.Duration

actual val notificationsModule: Module = module {
    single<AppNotifications> { WebNotifications }
}

/** Placeholder. */
private object WebNotifications : AppNotifications {
    override fun show(title: String, text: String, data: Map<String, String>) = Unit
    override fun schedule(id: Int, delay: Duration, title: String, text: String) = Unit
    override fun cancel(id: Int) = Unit
    override fun clear() = Unit
}
