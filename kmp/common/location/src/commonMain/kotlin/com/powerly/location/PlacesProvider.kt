package com.powerly.location

import com.powerly.core.domain.model.location.MyAddress

/** Finds addresses with the device's geocoder. */
interface PlacesProvider {

    /**
     * The address of a location, or null when there is none. Always null on web.
     *
     * @param lang The language code of the address, ex: "en". Null is the device's language.
     */
    suspend fun detectAddress(latitude: Double, longitude: Double, lang: String?): MyAddress?
}
