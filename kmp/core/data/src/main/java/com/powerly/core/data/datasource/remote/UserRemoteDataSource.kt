package com.powerly.core.data.datasource.remote

import com.powerly.core.data.api.ApiEndpoints
import com.powerly.core.data.model.LogoutBody
import com.powerly.core.data.model.RefreshToken
import com.powerly.core.data.model.UserUpdateBody
import com.powerly.core.data.model.user.UserDto
import com.powerly.core.data.model.user.toDomain
import com.powerly.core.domain.model.ApiStatus
import com.powerly.core.domain.model.AuthStatus
import com.powerly.core.domain.model.map
import com.powerly.core.domain.model.user.User
import com.powerly.core.network.KtorClient
import com.powerly.core.network.api.ApiResponse
import com.powerly.core.network.asErrorMessage
import com.powerly.core.network.isSuccessful
import com.powerly.core.network.needToRefreshToken
import com.powerly.core.network.safeApiActionRaw
import com.powerly.core.network.safeApiCall
import com.powerly.logging.AppLog
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.koin.core.annotation.Single

@Single
internal class UserRemoteDataSource(
    ktorClient: KtorClient,
) {
    private val client = ktorClient.client

    suspend fun getUser(): ApiStatus<User> = safeApiCall<UserDto> {
        client.get(ApiEndpoints.ME).body<ApiResponse<UserDto?>>()
    }.map { it.toDomain() }

    suspend fun updateUser(
        firstName: String? = null,
        lastName: String? = null,
        email: String? = null,
        password: String? = null,
        vatId: String? = null,
        countryId: Int? = null,
        currency: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ): ApiStatus<User> = safeApiCall<UserDto> {
        val body = UserUpdateBody(
            firstName = firstName,
            lastName = lastName,
            email = email,
            password = password,
            vatId = vatId,
            countryId = countryId,
            currency = currency,
            latitude = latitude,
            longitude = longitude
        )
        client.put(ApiEndpoints.ME) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.body<ApiResponse<UserDto?>>()
    }.map { it.toDomain() }

    suspend fun refreshToken(): ApiStatus<String> = safeApiCall<RefreshToken> {
        client.get(ApiEndpoints.TOKEN_REFRESH).body<ApiResponse<RefreshToken?>>()
    }.map { it.accessToken.orEmpty() }

    /**
     * Auth check is special: it inspects response headers (`Token-Refresh-Required`)
     * to decide between [AuthStatus.Success] and [AuthStatus.RefreshToken], so it
     * can't go through the generic [safeApiCall] helper.
     */
    suspend fun checkAuthentication(): AuthStatus = try {
        val response = client.get(ApiEndpoints.ME)
        if (response.isSuccessful) {
            val body = response.body<ApiResponse<UserDto>>()
            when {
                response.headers.needToRefreshToken() -> AuthStatus.RefreshToken
                body.hasData -> AuthStatus.Success(body.getData().toDomain())
                else -> AuthStatus.Error(body.getMessage())
            }
        } else AuthStatus.Error(response.asErrorMessage())
    } catch (e: Exception) {
        AppLog.e(TAG, "authentication request failed", e)
        AuthStatus.Error(e.asErrorMessage())
    }

    suspend fun logout(imei: String): ApiStatus<Boolean> = safeApiActionRaw {
        client.post(ApiEndpoints.LOGOUT) {
            contentType(ContentType.Application.Json)
            setBody(LogoutBody(imei))
        }
    }

    suspend fun deleteUser(): ApiStatus<Boolean> = safeApiActionRaw {
        client.delete(ApiEndpoints.ME)
    }

    private companion object {
        const val TAG = "UserRemoteDataSource"
    }
}
