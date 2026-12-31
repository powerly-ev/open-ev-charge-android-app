package com.powerly.core.data.datasource.remote

import com.powerly.core.data.api.ApiEndpoints
import com.powerly.core.data.model.powerly.ConnectorDto
import com.powerly.core.data.model.powerly.MediaDto
import com.powerly.core.data.model.powerly.PowerSourceDto
import com.powerly.core.data.model.powerly.ReviewDto
import com.powerly.core.data.model.powerly.toDomain
import com.powerly.core.domain.model.ApiStatus
import com.powerly.core.domain.model.SourceStatus
import com.powerly.core.domain.model.SourcesStatus
import com.powerly.core.domain.model.map
import com.powerly.core.domain.model.powerly.Connector
import com.powerly.core.domain.model.powerly.Media
import com.powerly.core.network.KtorClient
import com.powerly.core.network.api.ApiResponse
import com.powerly.core.network.api.BaseResponsePaginated
import com.powerly.core.network.asErrorMessage
import com.powerly.core.network.safeApiCall
import com.powerly.logging.AppLog
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import org.koin.core.annotation.Single

@Single
internal class PowerSourceRemoteDataSource(
    ktorClient: KtorClient,
) {
    private val client = ktorClient.client

    suspend fun getNearPowerSources(
        latitude: Double,
        longitude: Double,
        search: String? = null
    ): SourcesStatus = try {
        val response: BaseResponsePaginated<PowerSourceDto> = client.get(ApiEndpoints.SOURCES) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            if (search != null) parameter("search", search)
        }.body()
        if (response.hasData) {
            SourcesStatus.Success(response.data.orEmpty().map { it.toDomain() })
        } else SourcesStatus.Error(response.getMessage())
    } catch (e: ResponseException) {
        AppLog.e(TAG, "sources request failed", e)
        SourcesStatus.Error(e.asErrorMessage())
    } catch (e: Exception) {
        AppLog.e(TAG, "sources request failed", e)
        SourcesStatus.Error(e.asErrorMessage())
    }

    suspend fun getMedia(id: String): List<Media> {
        val result = safeApiCall<List<MediaDto>> {
            val endpoint = ApiEndpoints.media(id)
            client.get(endpoint).body<ApiResponse<List<MediaDto>?>>()
        }
        return (result as? ApiStatus.Success)?.data.orEmpty().map { it.toDomain() }
    }

    suspend fun getReviews(id: String, page: Int, limit: Int = 15): BaseResponsePaginated<ReviewDto> {
        val endpoint = ApiEndpoints.reviews(id)
        return client.get(endpoint) {
            parameter("page", page)
            parameter("limit", limit)
        }.body()
    }

    suspend fun getPowerSource(id: String): SourceStatus {
        val result = safeApiCall<PowerSourceDto> {
            val endpoint = ApiEndpoints.source(id)
            client.get(endpoint).body<ApiResponse<PowerSourceDto?>>()
        }.map { it.toDomain() }
        return when (result) {
            is ApiStatus.Success -> SourceStatus.Success(result.data)
            is ApiStatus.Error -> SourceStatus.Error(result.msg)
            is ApiStatus.Loading -> SourceStatus.Loading
        }
    }

    suspend fun getPowerSourceByIdentifier(identifier: String): SourceStatus {
        val result = safeApiCall<PowerSourceDto> {
            val endpoint = ApiEndpoints.byIdentifier(identifier)
            client.get(endpoint).body<ApiResponse<PowerSourceDto?>>()
        }.map { it.toDomain() }
        return when (result) {
            is ApiStatus.Success -> SourceStatus.Success(result.data)
            is ApiStatus.Error -> SourceStatus.Error(result.msg)
            is ApiStatus.Loading -> SourceStatus.Loading
        }
    }

    suspend fun connectors(): ApiStatus<List<Connector>> = safeApiCall<List<ConnectorDto>> {
        client.get(ApiEndpoints.CONNECTORS).body<ApiResponse<List<ConnectorDto>?>>()
    }.map { dtos -> dtos.map { it.toDomain() } }

    private companion object {
        const val TAG = "PowerSourceRemoteDataSource"
    }
}
