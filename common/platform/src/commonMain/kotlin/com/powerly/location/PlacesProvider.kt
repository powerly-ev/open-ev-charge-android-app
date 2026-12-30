package com.powerly.location

/** Finds addresses with the device's Geocoder. */
interface PlacesProvider {

    /** The country code of the mobile network, ex: `JO`. Android only. */
    val networkIso: String?

    /** The country code of the device's region setting, ex: `JO`. iOS and web only. */
    val regionIso: String?

    /**
     * The address of a location, or null when there is none. Always null on web.
     *
     * @param lang The language code of the address, ex: "en". Null is the device's language.
     */
    suspend fun detectAddress(latitude: Double, longitude: Double, lang: String?): DeviceAddress?
}

/** An address of the device's Geocoder. */
data class DeviceAddress(
    val addressLine: String?,
    val city: String?,
    val state: String?,
    val zipcode: String?,
    val countryCode: String?
)
