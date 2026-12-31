package com.powerly.core.managers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PusherMessageTest {

    @Test
    fun readsDataSentAsString() {
        val message = parsePusherMessage(
            """{"event":"App\\Events\\ChargePointConsumption","channel":"private-orders.7","data":"{\"order\":{\"id\":7}}"}"""
        )
        assertEquals("App\\Events\\ChargePointConsumption", message?.event)
        assertEquals("private-orders.7", message?.channel)
        assertEquals("""{"order":{"id":7}}""", message?.data)
    }

    @Test
    fun readsDataSentAsObject() {
        val message = parsePusherMessage("""{"event":"pusher:error","data":{"code":4001}}""")
        assertNull(message?.channel)
        assertEquals("""{"code":4001}""", message?.data)
    }

    @Test
    fun readsMessageWithoutData() {
        assertEquals("", parsePusherMessage("""{"event":"pusher:ping"}""")?.data)
    }

    @Test
    fun ignoresUnknownText() {
        assertNull(parsePusherMessage("not json"))
    }

    @Test
    fun buildsSubscription() {
        assertEquals(
            """{"event":"pusher:subscribe","data":{"channel":"private-orders.7","auth":"key:sign"}}""",
            pusherMessage("pusher:subscribe", "private-orders.7", "key:sign")
        )
    }
}
