package com.powerly.core.network

import com.powerly.core.network.api.ApiResponse
import com.powerly.core.domain.model.ApiStatus
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.HttpResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Wraps a Ktor call and maps its payload + HTTP errors into [ApiStatus]. */
suspend inline fun <T> safeApiCall(
    crossinline block: suspend () -> ApiResponse<T?>,
): ApiStatus<T> = try {
    val response = block()
    if (response.hasData) ApiStatus.Success(response.getData(), response.getMessage())
    else ApiStatus.Error(response.getMessage())
} catch (e: ResponseException) {
    logApiError(e)
    ApiStatus.Error(e.asErrorMessage())
} catch (e: Exception) {
    if (e is CancellationException) {
        currentCoroutineContext().ensureActive()
    }
    logApiError(e)
    ApiStatus.Error(e.asErrorMessage())
}

/** Like [safeApiCall] but reports success via [ApiResponse.isSuccess] (no payload). */
suspend inline fun safeApiAction(
    crossinline block: suspend () -> ApiResponse<*>,
): ApiStatus<Boolean> = try {
    val response = block()
    if (response.isSuccess) ApiStatus.Success(true)
    else ApiStatus.Error(response.getMessage())
} catch (e: ResponseException) {
    logApiError(e)
    ApiStatus.Error(e.asErrorMessage())
} catch (e: Exception) {
    if (e is CancellationException) {
        currentCoroutineContext().ensureActive()
    }
    logApiError(e)
    ApiStatus.Error(e.asErrorMessage())
}

/**
 * Like [safeApiAction] but takes a raw [HttpResponse] — for endpoints with no payload
 * whose success is determined by HTTP status alone (e.g. DELETE, logout).
 */
suspend inline fun safeApiActionRaw(
    crossinline block: suspend () -> HttpResponse,
): ApiStatus<Boolean> = try {
    val response = block()
    if (response.isSuccessful) ApiStatus.Success(true)
    else ApiStatus.Error(response.asErrorMessage())
} catch (e: ResponseException) {
    logApiError(e)
    ApiStatus.Error(e.asErrorMessage())
} catch (e: Exception) {
    if (e is CancellationException) {
        currentCoroutineContext().ensureActive()
    }
    logApiError(e)
    ApiStatus.Error(e.asErrorMessage())
}
