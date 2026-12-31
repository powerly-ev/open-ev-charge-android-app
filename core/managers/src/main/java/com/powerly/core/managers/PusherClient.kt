package com.powerly.core.managers

import com.powerly.logging.AppLog
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.http.parameters
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.readText
import io.ktor.websocket.send
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.ChannelResult
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Client of the Pusher protocol, for private channels.
 *
 * Reconnects when the connection drops, and joins its channels again.
 * Call it from the main thread; events are delivered there too.
 */
internal class PusherClient(
    engine: HttpClientEngine,
    private val host: String,
    private val key: String,
    private val userToken: String
) {
    private val httpClient = HttpClient(engine) { install(WebSockets) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** channel name -> event name -> listener */
    private val channels = mutableMapOf<String, MutableMap<String, (String) -> Unit>>()

    private var connection: Job? = null
    private var session: WebSocketSession? = null
    private var socketId: String? = null

    val isConnected: Boolean get() = socketId != null

    val isIdle: Boolean get() = channels.isEmpty()

    fun connect() {
        if (connection?.isActive == true) return
        connection = scope.launch { keepConnected() }
    }

    fun disconnect() {
        connection?.cancel()
        connection = null
        session = null
        socketId = null
    }

    /** Calls [onEvent] with the data of every [event] of [channel]. An event has one listener. */
    fun bind(channel: String, event: String, onEvent: (data: String) -> Unit) {
        val events = channels[channel]
        if (events != null) {
            if (event !in events) events[event] = onEvent
            return
        }
        channels[channel] = mutableMapOf(event to onEvent)
        join(channel)
    }

    /** Removes the listener, and leaves the channel when it was the last one. */
    fun unbind(channel: String, event: String) {
        val events = channels[channel] ?: return
        events.remove(event)
        if (events.isEmpty()) {
            channels.remove(channel)
            leave(channel)
        }
    }

    fun unsubscribeAll() {
        val names = channels.keys.toList()
        channels.clear()
        names.forEach(::leave)
    }

    private suspend fun keepConnected() {
        var attempts = 0
        while (true) {
            val closeCode = try {
                openConnection(onConnected = { attempts = 0 })
            } catch (e: Throwable) {
                currentCoroutineContext().ensureActive()
                AppLog.e(TAG, "connection failed", e)
                null
            }
            session = null
            socketId = null
            AppLog.i(TAG, "connection closed - $closeCode")

            if (closeCode in FATAL_CLOSE_CODES || attempts >= MAX_ATTEMPTS) return
            attempts++
            delay(minOf(attempts * attempts, MAX_DELAY_SECONDS).seconds)
        }
    }

    /** Stays in the connection until it closes, and returns the close code. */
    private suspend fun openConnection(onConnected: () -> Unit): Int? {
        var closeCode: Int? = null
        httpClient.webSocket("wss://$host:$PORT/app/$key?protocol=7&client=kmp&version=1.0") {
            session = this
            receiveMessages(onConnected)
            closeCode = withTimeoutOrNull(5.seconds) { closeReason.await() }?.code?.toInt()
        }
        return closeCode
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun DefaultClientWebSocketSession.receiveMessages(onConnected: () -> Unit) {
        var idleTimeout = MAX_IDLE
        var waitingForPong = false
        while (true) {
            val result = select<ChannelResult<Frame>?> {
                incoming.onReceiveCatching { it }
                onTimeout(if (waitingForPong) PONG_TIMEOUT else idleTimeout) { null }
            }
            if (result == null) {
                if (waitingForPong) error("no answer from the server")
                waitingForPong = true
                send(pusherMessage("pusher:ping"))
                continue
            }
            waitingForPong = false
            val frame = result.getOrNull() ?: return
            if (frame !is Frame.Text) continue
            val message = parsePusherMessage(frame.readText()) ?: continue
            AppLog.v(TAG, "message - $message")

            when (message.event) {
                "pusher:connection_established" -> {
                    val data = message.data.asJsonObject()
                    data?.get("activity_timeout")?.jsonPrimitive?.intOrNull?.let {
                        idleTimeout = minOf(it.seconds, MAX_IDLE)
                    }
                    socketId = data?.get("socket_id")?.jsonPrimitive?.contentOrNull
                    onConnected()
                    channels.keys.toList().forEach(::join)
                }

                "pusher:ping" -> send(pusherMessage("pusher:pong"))
                "pusher:error" -> AppLog.e(TAG, "error - ${message.data}")
                else -> channels[message.channel]?.get(message.event)?.invoke(message.data)
            }
        }
    }

    /** Joins the channel now, or once connected. */
    private fun join(channel: String) {
        val session = session ?: return
        val socketId = socketId ?: return
        scope.launch {
            try {
                val auth = authorize(channel, socketId)
                // the channel or the connection may be gone by now
                if (channel !in channels || this@PusherClient.socketId != socketId) return@launch
                session.send(pusherMessage("pusher:subscribe", channel, auth))
            } catch (e: Throwable) {
                currentCoroutineContext().ensureActive()
                AppLog.e(TAG, "can't subscribe to $channel", e)
            }
        }
    }

    private fun leave(channel: String) {
        val session = session ?: return
        if (socketId == null) return
        scope.launch {
            try {
                // the channel may have been joined again
                if (channel !in channels) session.send(pusherMessage("pusher:unsubscribe", channel))
            } catch (e: Throwable) {
                currentCoroutineContext().ensureActive()
                AppLog.e(TAG, "can't unsubscribe from $channel", e)
            }
        }
    }

    /** Asks the backend to sign the subscription to a private channel. */
    private suspend fun authorize(channel: String, socketId: String): String {
        val response = httpClient.submitForm(
            url = "https://$host/broadcasting/auth",
            formParameters = parameters {
                append("socket_id", socketId)
                append("channel_name", channel)
            }
        ) {
            header("Authorization", "Bearer $userToken")
        }
        val body = response.bodyAsText()
        check(response.status.isSuccess()) { "authorization failed - ${response.status} $body" }
        return Json.parseToJsonElement(body).jsonObject.getValue("auth").jsonPrimitive.content
    }

    private companion object {
        const val TAG = "PusherClient"
        const val PORT = 443
        const val MAX_ATTEMPTS = 6
        const val MAX_DELAY_SECONDS = 30

        /** Close codes after which the server refuses the same connection again. */
        val FATAL_CLOSE_CODES = 4000..4099

        // iOS closes a socket that is silent for 60 seconds
        val MAX_IDLE: Duration = 30.seconds
        val PONG_TIMEOUT: Duration = 30.seconds
    }
}

internal data class PusherMessage(
    val event: String,
    val channel: String?,
    val data: String
)

/** Reads a server message, or returns null when it isn't one. The data is a JSON string or an object. */
internal fun parsePusherMessage(text: String): PusherMessage? = try {
    val message = Json.parseToJsonElement(text).jsonObject
    PusherMessage(
        event = message.getValue("event").jsonPrimitive.content,
        channel = message["channel"]?.jsonPrimitive?.contentOrNull,
        data = message["data"].asText()
    )
} catch (e: Exception) {
    AppLog.e("PusherClient", "unknown message - $text", e)
    null
}

/** Builds a client message. */
internal fun pusherMessage(event: String, channel: String? = null, auth: String? = null): String =
    buildJsonObject {
        put("event", event)
        putJsonObject("data") {
            channel?.let { put("channel", it) }
            auth?.let { put("auth", it) }
        }
    }.toString()

private fun JsonElement?.asText(): String = when (this) {
    null, JsonNull -> ""
    is JsonPrimitive -> content
    else -> toString()
}

private fun String.asJsonObject() = ifEmpty { null }?.let { Json.parseToJsonElement(it).jsonObject }
