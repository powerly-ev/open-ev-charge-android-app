package com.powerly.location

import com.powerly.core.domain.model.location.Target

/** Google Places search. Finds nothing on web, or without a `PLACES_API_KEY`. */
interface PlacesSearch {

    /** The places matching [query]. Empty when nothing matches or the search fails. */
    suspend fun autoComplete(query: String): List<PlaceItem>

    /** The location of a place, or null when it can't be fetched. */
    suspend fun fetchLocation(placeId: String): Target?
}

/**
 * A place found by [PlacesSearch.autoComplete].
 *
 * @property placeId The ID of the place.
 * @property primary The primary text describing the place.
 * @property secondary The secondary text describing the place.
 * @property description The full description of the place.
 */
data class PlaceItem(
    val placeId: String = "",
    val primary: String = "",
    val secondary: String = "",
    val description: String = ""
)
