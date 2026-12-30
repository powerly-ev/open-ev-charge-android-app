package com.powerly.location

import com.powerly.core.config.BuildInfo
import com.powerly.http.createHttpEngine
import com.powerly.logging.AppLog
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.koin.core.annotation.Single
import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleLanguageCode
import platform.Foundation.currentLocale

/** Searches with the Places web service. The key must allow this app's bundle ID. */
@Single(binds = [PlacesSearch::class])
internal class IosPlacesSearch : PlacesSearch {

    private val apiKey = BuildInfo.PLACES_API_KEY
    private val client by lazy { HttpClient(createHttpEngine()) { expectSuccess = true } }
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun autoComplete(query: String): List<PlaceItem> {
        if (apiKey.isBlank() || query.isBlank()) return emptyList()
        AppLog.v(TAG, "autoCompletePlaces - $query")
        val body = buildJsonObject {
            put("input", query)
            put("languageCode", language)
        }
        val response = request {
            client.post("$BASE_URL/places:autocomplete") {
                googleHeaders()
                contentType(ContentType.Application.Json)
                setBody(body.toString())
            }.bodyAsText().let { json.decodeFromString<AutocompleteResponse>(it) }
        }
        return response?.suggestions.orEmpty().mapNotNull { it.placePrediction }.map {
            PlaceItem(
                placeId = it.placeId,
                primary = it.structuredFormat.mainText.text,
                secondary = it.structuredFormat.secondaryText.text,
                description = it.text.text
            )
        }
    }

    override suspend fun fetchLocation(placeId: String): DeviceLocation? {
        if (apiKey.isBlank()) return null
        AppLog.i(TAG, "fetchPlaceLocation - $placeId")
        val response = request {
            client.get("$BASE_URL/places/$placeId") {
                googleHeaders()
                header("X-Goog-FieldMask", "location")
            }.bodyAsText().let { json.decodeFromString<PlaceResponse>(it) }
        }
        return response?.location?.let { DeviceLocation(it.latitude, it.longitude) }
    }

    private val language: String
        get() = NSLocale.currentLocale.objectForKey(NSLocaleLanguageCode) as? String ?: "en"

    private fun HttpRequestBuilder.googleHeaders() {
        header("X-Goog-Api-Key", apiKey)
        header("X-Ios-Bundle-Identifier", NSBundle.mainBundle.bundleIdentifier.orEmpty())
    }

    /** The response, or null when the request fails. */
    private suspend fun <T> request(block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppLog.e(TAG, "places request failed", e)
        null
    }

    private companion object {
        const val TAG = "PlacesManager"
        const val BASE_URL = "https://places.googleapis.com/v1"
    }
}

@Serializable
private data class AutocompleteResponse(val suggestions: List<Suggestion> = emptyList())

@Serializable
private data class Suggestion(val placePrediction: PlacePrediction? = null)

@Serializable
private data class PlacePrediction(
    val placeId: String,
    val text: PlaceText = PlaceText(),
    val structuredFormat: StructuredFormat = StructuredFormat()
)

@Serializable
private data class StructuredFormat(
    val mainText: PlaceText = PlaceText(),
    val secondaryText: PlaceText = PlaceText()
)

@Serializable
private data class PlaceText(val text: String = "")

@Serializable
private data class PlaceResponse(val location: PlaceLocation? = null)

// the service leaves out a coordinate that is 0
@Serializable
private data class PlaceLocation(val latitude: Double = 0.0, val longitude: Double = 0.0)
