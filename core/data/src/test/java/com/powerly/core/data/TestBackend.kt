package com.powerly.core.data

import com.powerly.core.database.LocalDataSource
import com.powerly.core.database.StorageManager
import com.powerly.core.network.DeviceHelper
import com.powerly.core.network.KtorClient
import com.powerly.storage.SecureStorage
import com.russhwolf.settings.MapSettings
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers

/** In-memory storage, and a server that answers with [replies]. Other requests get a 500. */
internal class TestBackend {
    private val settings = MapSettings()
    val localDataSource = LocalDataSource(settings)
    val storage = StorageManager(
        settings, InMemorySecureStorage(), localDataSource, Dispatchers.Unconfined
    )
    val deviceHelper = DeviceHelper()

    /** Replies by request, ex: `"GET users/me"`. */
    val replies = mutableMapOf<String, String>()

    /** The method and path of each request received. */
    val requests = mutableListOf<String>()

    val ktorClient = KtorClient(deviceHelper, storage, MockEngine { request ->
        val path = "/" + request.url.encodedPath.trimStart('/')
        requests += request.method.value + " " + path
        // the base url can have a path of its own
        val reply = replies.entries.firstOrNull { (key, _) ->
            val (method, endpoint) = key.split(' ')
            method == request.method.value && path.endsWith("/$endpoint")
        }?.value
        respond(
            content = reply ?: """{"success":0,"message":"down"}""",
            status = if (reply != null) HttpStatusCode.OK else HttpStatusCode.InternalServerError,
            headers = headersOf(HttpHeaders.ContentType, "application/json")
        )
    })
}

private class InMemorySecureStorage : SecureStorage {
    private val values = mutableMapOf<String, String>()
    override fun get(key: String): String? = values[key]
    override fun set(key: String, value: String) {
        values[key] = value
    }

    override fun remove(key: String) {
        values.remove(key)
    }
}
