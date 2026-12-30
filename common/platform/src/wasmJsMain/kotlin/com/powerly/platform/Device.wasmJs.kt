@file:OptIn(ExperimentalWasmJsInterop::class)

package com.powerly.platform

private fun userAgent(): String = js("navigator.userAgent")
private fun isBrowserOnline(): Boolean = js("navigator.onLine")

actual val device: Device = WebDevice

private object WebDevice : Device {
    override val type = 3
    override val model = "Browser"
    override val version: String get() = userAgent()
    override fun appLink(applicationId: String) = "https://www.powerly.app"
    override suspend fun isOnline(): Boolean = isBrowserOnline()
}
