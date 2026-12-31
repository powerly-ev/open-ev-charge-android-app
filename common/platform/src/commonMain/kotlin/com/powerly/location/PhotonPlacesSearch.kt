package com.powerly.location

import com.powerly.http.createHttpEngine
import com.powerly.logging.AppLog
import com.powerly.platform.device
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

private const val TAG = "PlacesManager"

/** The public Photon server is for occasional searches. Replace it with your own server for production. */
private const val PHOTON_URL = "https://photon.komoot.io/api/"

/** The languages of the server. Other languages get the local names. */
private val photonLanguages = setOf("en", "de", "fr")

private const val MAX_RESULTS = 10

private val json = Json { ignoreUnknownKeys = true }

/** Searches OpenStreetMap places with Photon, which needs no key. */
@Single(binds = [PlacesSearch::class])
internal class PhotonPlacesSearch : PlacesSearch {

    private val client by lazy { HttpClient(createHttpEngine()) { expectSuccess = true } }

    override suspend fun autoComplete(query: String): List<PlaceItem> {
        if (query.isBlank()) return emptyList()
        AppLog.v(TAG, "autoCompletePlaces - $query")
        val language = device.language
        return try {
            client.get(PHOTON_URL) {
                parameter("q", query)
                parameter("limit", MAX_RESULTS)
                if (language in photonLanguages) parameter("lang", language)
            }.bodyAsText().let { parsePhotonPlaces(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) { // on web a failed connection is an Error
            AppLog.e(TAG, "places request failed", e)
            emptyList()
        }
    }

    override suspend fun fetchLocation(placeId: String): DeviceLocation? = photonLocation(placeId)
}

/** The places of a Photon response. The ID of a place holds its location, ex: "25.19,55.27". */
internal fun parsePhotonPlaces(response: String): List<PlaceItem> =
    json.decodeFromString<PhotonResponse>(response).features.mapNotNull { feature ->
        val (longitude, latitude) = feature.geometry.coordinates.takeIf { it.size >= 2 }
            ?: return@mapNotNull null
        val place = feature.properties
        val street = listOfNotNull(place.street, place.housenumber).joinToString(" ")
        val primary = place.name ?: street.ifBlank { return@mapNotNull null }
        val secondary = listOfNotNull(street, place.city, place.state, place.country)
            .filter { it.isNotBlank() && it != primary }
            .distinct()
            .joinToString(", ")
        PlaceItem(
            placeId = "$latitude,$longitude",
            primary = primary,
            secondary = secondary,
            description = listOf(primary, secondary).filter { it.isNotBlank() }.joinToString(", ")
        )
    }

/** The location in the ID of a Photon place, or null when it isn't one. */
internal fun photonLocation(placeId: String): DeviceLocation? {
    val latitude = placeId.substringBefore(',').toDoubleOrNull() ?: return null
    val longitude = placeId.substringAfter(',', "").toDoubleOrNull() ?: return null
    return DeviceLocation(latitude, longitude)
}

@Serializable
private data class PhotonResponse(val features: List<PhotonFeature> = emptyList())

@Serializable
private data class PhotonFeature(val geometry: PhotonGeometry, val properties: PhotonPlace)

@Serializable
private data class PhotonGeometry(val coordinates: List<Double> = emptyList())

@Serializable
private data class PhotonPlace(
    val name: String? = null,
    val street: String? = null,
    val housenumber: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null
)
