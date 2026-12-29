package com.powerly.core.network

import com.powerly.core.database.LocalDataSource
import com.powerly.core.database.StorageManager
import com.powerly.core.domain.model.ApiStatus
import com.powerly.core.domain.model.user.User
import com.powerly.core.network.api.ApiErrorConstants
import com.powerly.core.network.api.ApiResponse
import com.powerly.storage.SecureStorage
import com.russhwolf.settings.MapSettings
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class KtorClientTest {
    private val settings = MapSettings()
    private val storage = StorageManager(
        settings, InMemorySecureStorage(), LocalDataSource(settings), Dispatchers.Unconfined
    )
    private val json = headersOf(HttpHeaders.ContentType, "application/json")

    private fun client(handler: MockRequestHandler) =
        KtorClient(DeviceHelper(), storage, MockEngine(handler)).client

    @Test
    fun sendsTheTokenAndLanguage() = runTest {
        val client = client { respond("""{"success":1,"data":"ok"}""", headers = json) }
        val engine = client.engine as MockEngine

        client.get("users/me")
        storage.saveLogin(User(id = 1, accessToken = "secret"))
        storage.setCurrentLanguage("ar")
        client.get("users/me")
        storage.setCurrentLanguage("de")
        client.get("users/me")

        val headers = engine.requestHistory.map { it.headers }
        assertNull(headers[0][HttpHeaders.Authorization])
        assertEquals("Bearer secret", headers[1][HttpHeaders.Authorization])
        assertEquals(listOf("en", "ar", "en"), headers.map { it[HttpHeaders.AcceptLanguage] })
    }

    @Test
    fun returnsTheData() = runTest {
        val client = client { respond("""{"success":1,"results":"ok","msg":"done"}""", headers = json) }
        val result = safeApiCall<String> { client.get("any").body<ApiResponse<String?>>() }

        assertIs<ApiStatus.Success<String>>(result)
        assertEquals("ok", result.data)
        assertEquals("done", result.msg?.value)
    }

    @Test
    fun returnsTheServerErrorWithItsCode() = runTest {
        val client = client {
            respond("""{"success":0,"message":"Not found"}""", HttpStatusCode.NotFound, json)
        }
        val result = safeApiActionRaw { client.delete("any") }

        assertIs<ApiStatus.Error>(result)
        assertEquals("Not found", result.msg.value)
        assertEquals(ApiErrorConstants.NOT_FOUND, result.msg.code)
    }

    @Test
    fun aFailedConnectionIsReturnedAsAnError() = runTest {
        // the web engine throws an Error, not an Exception
        val client = client { throw Error("Fail to fetch") }
        val result = safeApiCall<String> { client.get("any").body<ApiResponse<String?>>() }

        assertIs<ApiStatus.Error>(result)
        assertEquals("Fail to fetch", result.msg.value)
    }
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
