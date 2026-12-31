package com.powerly.google

import GoogleMaps.GMSServices
import com.powerly.core.config.BuildInfo
import kotlinx.cinterop.ExperimentalForeignApi

@OptIn(ExperimentalForeignApi::class)
internal actual fun initGoogleMaps() {
    GMSServices.provideAPIKey(BuildInfo.PLACES_API_KEY)
}
