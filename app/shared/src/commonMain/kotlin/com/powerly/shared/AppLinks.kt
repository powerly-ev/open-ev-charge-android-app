package com.powerly.shared

import com.powerly.logging.AppLog
import com.powerly.navigation.CONSTANTS.POWER_SOURCE_ID
import com.powerly.navigation.DeepLink
import io.ktor.http.parseQueryString

/** Handles the web links and notifications that open the app. */
object AppLinks {
    private const val TAG = "AppLinks"

    /**
     * Opens the station of a tapped web link or notification. Does nothing when there is none.
     *
     * @param url the web link, ex: `https://www.powerly.app/charging-point/?cp_id=ABC`.
     * @param identifier the station's identifier in a notification.
     */
    fun onOpened(url: String?, identifier: String?) {
        AppLog.i(TAG, "onOpened - url = $url, identifier = $identifier")
        val station = identifier?.takeIf { it.isNotBlank() } ?: url?.let { powerSourceId(it) }
        if (station != null) DeepLink.openPowerSource(station)
    }

    /** The station's identifier in a link, or null when it has none. */
    internal fun powerSourceId(url: String): String? {
        val query = url.substringBefore('#').substringAfter('?', "")
        return parseQueryString(query)[POWER_SOURCE_ID]?.takeIf { it.isNotBlank() }
    }
}
