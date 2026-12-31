package com.powerly.google

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import com.powerly.core.config.BuildInfo
import com.powerly.location.DeviceLocation
import com.powerly.location.PlaceItem
import com.powerly.location.PlacesSearch
import com.powerly.logging.AppLog
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.annotation.Single
import kotlin.coroutines.resume

/** Searches with the Google Places SDK. */
@Single(binds = [PlacesSearch::class])
internal class GooglePlacesSearch(private val context: Context) : PlacesSearch {

    private val apiKey = BuildInfo.PLACES_API_KEY

    private val placesClient: PlacesClient? by lazy {
        if (apiKey.isBlank()) return@lazy null
        Places.initializeWithNewPlacesApiEnabled(context, apiKey)
        Places.createClient(context)
    }

    override suspend fun autoComplete(query: String): List<PlaceItem> {
        if (query.isBlank()) return emptyList()
        AppLog.v(TAG, "autoCompletePlaces - $query")
        val request = FindAutocompletePredictionsRequest.builder()
            .setSessionToken(AutocompleteSessionToken.newInstance())
            .setQuery(query)
            .build()
        val response = placesClient?.findAutocompletePredictions(request)?.await()
        return response?.autocompletePredictions.orEmpty().map { prediction ->
            PlaceItem(
                placeId = prediction.placeId,
                primary = prediction.getPrimaryText(null).toString(),
                secondary = prediction.getSecondaryText(null).toString(),
                description = prediction.getFullText(null).toString()
            )
        }
    }

    override suspend fun fetchLocation(placeId: String): DeviceLocation? {
        AppLog.i(TAG, "fetchPlaceLocation - $placeId")
        val request = FetchPlaceRequest.builder(placeId, listOf(Place.Field.LOCATION)).build()
        val location = placesClient?.fetchPlace(request)?.await()?.place?.location
        return location?.let { DeviceLocation(it.latitude, it.longitude) }
    }

    /** The result of the task, or null when it fails. */
    private suspend fun <T : Any> Task<T>.await(): T? = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            task.exception?.let { AppLog.e(TAG, "places request failed", it) }
            continuation.resume(if (task.isSuccessful) task.result else null)
        }
    }

    private companion object {
        const val TAG = "PlacesManager"
    }
}
