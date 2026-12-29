package com.powerly.core.network.api

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class FlexibleBooleanSerializerTest {

    @Test
    fun readsEveryFormOfABoolean() {
        mapOf(
            "true" to true, "1" to true, "\"1\"" to true, "\"True\"" to true,
            "false" to false, "0" to false, "\"0\"" to false, "2" to false, "null" to false,
        ).forEach { (text, expected) ->
            assertEquals(expected, Json.decodeFromString(FlexibleBooleanSerializer, text), text)
        }
    }
}
