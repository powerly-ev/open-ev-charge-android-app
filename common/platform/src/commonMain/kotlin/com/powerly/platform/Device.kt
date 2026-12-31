package com.powerly.platform

/** The device the app runs on. */
interface Device {
    /** The backend's number for the platform: 1 Android, 2 iOS, 3 web. */
    val type: Int

    /** ex: `Samsung SM-S921B`, `Apple iPhone16,1` */
    val model: String

    /** The system version, ex: `16`. */
    val version: String

    /** The language code, ex: `en`. */
    val language: String

    /** The link to the app's store page. */
    fun appLink(applicationId: String): String

    suspend fun isOnline(): Boolean
}

expect val device: Device
