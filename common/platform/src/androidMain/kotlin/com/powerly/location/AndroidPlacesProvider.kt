package com.powerly.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.telephony.TelephonyManager
import com.powerly.logging.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single
import java.util.Locale
import kotlin.coroutines.resume

@Single(binds = [PlacesProvider::class])
internal class AndroidPlacesProvider(private val context: Context) : PlacesProvider {

    override val networkIso: String?
        get() {
            val manager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            return manager?.networkCountryIso
        }

    override val regionIso: String? = null

    override suspend fun detectAddress(
        latitude: Double,
        longitude: Double,
        lang: String?
    ): DeviceAddress? = withContext(Dispatchers.IO) {
        try {
            val locale = lang?.let { Locale.forLanguageTag(it) } ?: Locale.getDefault()
            findAddress(Geocoder(context, locale), latitude, longitude)?.toDeviceAddress()
        } catch (e: Exception) {
            AppLog.e(TAG, "can't detect the address", e)
            null
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun findAddress(
        geocoder: Geocoder,
        latitude: Double,
        longitude: Double
    ): Address? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
        }
        return suspendCancellableCoroutine { continuation ->
            geocoder.getFromLocation(
                latitude, longitude, 1,
                object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) =
                        continuation.resume(addresses.firstOrNull())

                    override fun onError(errorMessage: String?) {
                        AppLog.e(TAG, "Error: $errorMessage")
                        continuation.resume(null)
                    }
                }
            )
        }
    }

    private fun Address.toDeviceAddress() = DeviceAddress(
        addressLine = getAddressLine(0),
        city = locality,
        state = subAdminArea,
        zipcode = postalCode,
        countryCode = countryCode
    )

    private companion object {
        const val TAG = "PlacesProvider"
    }
}
