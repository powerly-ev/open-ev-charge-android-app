package com.powerly.core.managers

import com.powerly.core.domain.model.location.MyAddress
import com.powerly.core.domain.model.location.Target
import com.powerly.location.PlaceItem
import com.powerly.location.PlacesProvider
import com.powerly.location.PlacesSearch
import org.koin.core.annotation.Single

/** Searches places, and finds the address of a location. */
@Single
class PlacesManager(
    private val placesProvider: PlacesProvider,
    private val placesSearch: PlacesSearch
) {
    /** The places matching [query]. Empty when nothing matches or the search fails. */
    suspend fun autoCompletePlaces(query: String): List<PlaceItem> =
        placesSearch.autoComplete(query)

    /** The location of a place, or null when it can't be fetched. */
    suspend fun fetchPlaceLocation(placeId: String): Target? =
        placesSearch.fetchLocation(placeId)?.toTarget()

    /**
     * Finds the address of a location, or null when there is none.
     *
     * @param lang The language code of the address, ex: "en". Null is the device's language.
     */
    suspend fun detectAddress(
        latitude: Double,
        longitude: Double,
        lang: String? = null
    ): MyAddress? = placesProvider.detectAddress(latitude, longitude, lang)?.toMyAddress()
}
