@file:OptIn(ExperimentalForeignApi::class)

package com.powerly.platform

import com.powerly.core.config.BuildInfo
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleLanguageCode
import platform.Foundation.currentLocale
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_cancel
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.UIKit.UIDevice
import platform.darwin.dispatch_get_main_queue
import platform.posix.uname
import platform.posix.utsname
import kotlin.coroutines.resume

actual val device: Device = IosDevice

private object IosDevice : Device {
    override val type = 2

    override val model: String
        get() = memScoped {
            val info = alloc<utsname>()
            uname(info.ptr)
            "Apple " + info.machine.toKString()
        }

    override val version: String get() = UIDevice.currentDevice.systemVersion

    override val language: String
        get() = NSLocale.currentLocale.objectForKey(NSLocaleLanguageCode) as? String ?: "en"

    /** The app's page in the App Store, or the store itself when the app has no id. */
    override fun appLink(applicationId: String): String {
        val id = BuildInfo.APP_STORE_ID
        return if (id.isEmpty()) "https://apps.apple.com" else "https://apps.apple.com/app/id$id"
    }

    override suspend fun isOnline(): Boolean = suspendCancellableCoroutine { continuation ->
        val monitor = nw_path_monitor_create()
        nw_path_monitor_set_queue(monitor, dispatch_get_main_queue())
        nw_path_monitor_set_update_handler(monitor) { path ->
            nw_path_monitor_cancel(monitor)
            if (continuation.isActive) {
                continuation.resume(nw_path_get_status(path) == nw_path_status_satisfied)
            }
        }
        continuation.invokeOnCancellation { nw_path_monitor_cancel(monitor) }
        nw_path_monitor_start(monitor)
    }
}
