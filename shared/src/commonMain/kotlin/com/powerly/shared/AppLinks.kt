package com.powerly.shared

import com.powerly.logging.AppLog
import com.powerly.navigation.CONSTANTS.POWER_SOURCE_ID
import com.powerly.navigation.DeepLink
import io.ktor.http.parseQueryString

/** Handles the web links that open the app. */
object AppLinks {
    private const val TAG = "AppLinks"

    /** Opens the station of a link, ex: `https://www.powerly.app/charging-point/?cp_id=ABC`. */
    fun onLinkOpened(url: String) {
        AppLog.i(TAG, "onLinkOpened - $url")
        powerSourceId(url)?.let { DeepLink.openPowerSource(it) }
    }

    /** The station's identifier in a link, or null when it has none. */
    internal fun powerSourceId(url: String): String? {
        val query = url.substringBefore('#').substringAfter('?', "")
        return parseQueryString(query)[POWER_SOURCE_ID]?.takeIf { it.isNotBlank() }
    }
}
