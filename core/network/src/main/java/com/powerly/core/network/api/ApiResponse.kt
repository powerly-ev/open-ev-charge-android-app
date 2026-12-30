package com.powerly.core.network.api

import com.powerly.core.domain.model.Message
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@OptIn(ExperimentalSerializationApi::class)
@Serializable
open class ApiResponse<T>(
    @JsonNames("data", "results") private val data: T? = null,
    private val success: Int = 0,
    @JsonNames("message", "msg") private val message: String? = null
) {
    val hasData: Boolean get() = this.data != null
    val isSuccess get() = this.success == 1
    fun getData() = this.data!!
    fun getMessage(code: Int? = null): Message = Message(
        value = message.orEmpty(),
        type = if (isSuccess) Message.SUCCESS else Message.ERROR,
        code = code
    )
}

