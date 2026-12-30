package com.powerly.ui.map

import GoogleMaps.GMSServices
import com.powerly.core.config.BuildInfo
import com.powerly.logging.AppLog
import kotlinx.cinterop.ExperimentalForeignApi

@OptIn(ExperimentalForeignApi::class)
private val initialized: Boolean by lazy {
    val key = BuildInfo.PLACES_API_KEY
    if (key.isBlank()) {
        AppLog.e("GoogleMaps", "PLACES_API_KEY is empty, so the map can't be shown")
        false
    } else {
        GMSServices.provideAPIKey(key)
        true
    }
}

internal actual fun initGoogleMaps(): Boolean = initialized
