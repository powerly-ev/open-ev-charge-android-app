package com.powerly.platform

import android.os.Build
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Locale

actual val device: Device = AndroidDevice

private object AndroidDevice : Device {
    override val type = 1

    override val model: String
        get() {
            val manufacturer = Build.MANUFACTURER.orEmpty()
            val buildModel = Build.MODEL.orEmpty()
            val name = if (buildModel.startsWith(manufacturer, ignoreCase = true)) buildModel
            else "$manufacturer $buildModel"
            return name.replaceFirstChar { it.uppercaseChar() }
        }

    override val version: String get() = Build.VERSION.RELEASE.orEmpty()

    override val language: String get() = Locale.getDefault().language

    override fun appLink(applicationId: String) =
        "https://play.google.com/store/apps/details?id=$applicationId"

    override suspend fun isOnline(): Boolean = withContext(ioDispatcher) {
        try {
            Socket().use { it.connect(InetSocketAddress("8.8.8.8", 53), TIMEOUT_MS) }
            true
        } catch (_: IOException) {
            false
        }
    }

    private const val TIMEOUT_MS = 5000
}
