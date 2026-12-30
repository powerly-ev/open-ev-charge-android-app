package com.powerly.location

import com.powerly.logging.AppLog
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.annotation.Single
import platform.CoreLocation.CLGeocoder
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLPlacemark
import platform.Foundation.NSLocale
import kotlin.coroutines.resume

@Single(binds = [PlacesProvider::class])
internal class IosPlacesProvider : PlacesProvider {

    override suspend fun detectAddress(
        latitude: Double,
        longitude: Double,
        lang: String?
    ): DeviceAddress? = suspendCancellableCoroutine { continuation ->
        val geocoder = CLGeocoder()
        continuation.invokeOnCancellation { geocoder.cancelGeocode() }
        geocoder.reverseGeocodeLocation(
            location = CLLocation(latitude = latitude, longitude = longitude),
            preferredLocale = lang?.let { NSLocale(localeIdentifier = it) }
        ) { placemarks, error ->
            if (error != null) {
                AppLog.e("PlacesProvider", "can't detect the address - ${error.localizedDescription}")
            }
            val placemark = placemarks?.firstOrNull() as? CLPlacemark
            if (continuation.isActive) continuation.resume(placemark?.toDeviceAddress())
        }
    }

    private fun CLPlacemark.toDeviceAddress() = DeviceAddress(
        // the full address, like on Android
        addressLine = listOfNotNull(name, locality, administrativeArea, postalCode, country)
            .distinct()
            .joinToString(", "),
        city = locality,
        state = subAdministrativeArea,
        zipcode = postalCode,
        countryCode = ISOcountryCode
    )
}
