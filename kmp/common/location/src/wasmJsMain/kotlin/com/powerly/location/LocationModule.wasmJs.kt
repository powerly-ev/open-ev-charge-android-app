@file:OptIn(ExperimentalWasmJsInterop::class)

package com.powerly.location

import com.powerly.core.domain.model.location.MyAddress
import com.powerly.core.domain.model.location.Target
import com.powerly.logging.AppLog
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.coroutines.resume

actual val locationModule: Module = module {
    single<UserLocationProvider> { WebUserLocationProvider }
    single<PlacesProvider> { WebPlacesProvider }
    single<PlacesSearch> { WebPlacesSearch }
    single<DeviceCountry> { WebDeviceCountry }
}

private object WebUserLocationProvider : UserLocationProvider {
    override val permissionGranted = true
    override val serviceEnabled: Boolean get() = isGeolocationSupported()

    override suspend fun requestPhysicalLocation() = getLocation(maxAgeMs = 60_000)

    override suspend fun requestUpdatedPhysicalLocation() = getLocation(maxAgeMs = 0)

    private suspend fun getLocation(maxAgeMs: Int): Target? {
        if (!serviceEnabled) return null
        return suspendCancellableCoroutine { continuation ->
            getCurrentPosition(
                maxAgeMs = maxAgeMs,
                onSuccess = { latitude, longitude ->
                    if (continuation.isActive) continuation.resume(Target(latitude, longitude))
                },
                onError = { message ->
                    AppLog.e("LOCATION_MANAGER", "can't get the location - $message")
                    if (continuation.isActive) continuation.resume(null)
                }
            )
        }
    }
}

/** Placeholder. */
private object WebPlacesProvider : PlacesProvider {
    override suspend fun detectAddress(
        latitude: Double,
        longitude: Double,
        lang: String?
    ): MyAddress? = null
}

/** Placeholder. */
private object WebPlacesSearch : PlacesSearch {
    override suspend fun autoComplete(query: String): List<PlaceItem> = emptyList()
    override suspend fun fetchLocation(placeId: String): Target? = null
}

private object WebDeviceCountry : DeviceCountry {
    override val networkIso: String? = null
    override val regionIso: String? get() = browserRegion().ifEmpty { null }
}

private fun isGeolocationSupported(): Boolean = js("'geolocation' in navigator")

private fun browserRegion(): String = js("(new Intl.Locale(navigator.language).region || '')")

private fun getCurrentPosition(
    maxAgeMs: Int,
    onSuccess: (Double, Double) -> Unit,
    onError: (String) -> Unit
): Unit = js(
    """{
        navigator.geolocation.getCurrentPosition(
            function (position) { onSuccess(position.coords.latitude, position.coords.longitude); },
            function (error) { onError(error.message); },
            { enableHighAccuracy: true, timeout: 30000, maximumAge: maxAgeMs }
        );
    }"""
)
