package com.powerly.core.managers

import com.powerly.core.data.model.powerly.SessionDto
import com.powerly.core.data.model.powerly.toDomain
import com.powerly.core.database.StorageManager
import com.powerly.core.domain.manager.PusherManager
import com.powerly.core.domain.model.powerly.Session
import com.powerly.core.network.DeviceHelper
import com.powerly.logging.AppLog
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

@Single(binds = [PusherManager::class])
internal class PusherManagerImpl(
    private val storageManager: StorageManager,
    private val deviceHelper: DeviceHelper,
    private val engine: HttpClientEngine
) : PusherManager {

    private var pusher: PusherClient? = null

    companion object {
        private const val TAG = "PusherManager"
        private const val CHANNEL_CHARGING = "private-orders"
        private const val EVENT_CHARGING_COMPLETED = "App\\Events\\ChargePointOrderCompleted"
        private const val EVENT_CHARGING = "App\\Events\\ChargePointConsumption"
    }

    override suspend fun initPusherManager() {
        AppLog.i(TAG, "initPusherManager")
        val userToken = storageManager.getUserToken()
        pusher?.disconnect()
        pusher = PusherClient(
            engine = engine,
            host = deviceHelper.pusherHost,
            key = deviceHelper.pusherKey,
            userToken = userToken
        )
    }

    override val isConnected: Boolean get() = pusher?.isConnected == true

    override fun connect() {
        AppLog.i(TAG, "attempt to connect")
        pusher?.connect()
    }

    override fun disconnectIfIdle() {
        val pusher = pusher ?: return
        if (pusher.isIdle) {
            pusher.disconnect()
            AppLog.i(TAG, "disconnectIfIdle")
        }
    }

    override fun disconnect() {
        pusher?.unsubscribeAll()
        pusher?.disconnect()
        AppLog.i(TAG, "disconnect")
    }

///////////////////////////////////////////////////

    private val _sessionCompletion = MutableStateFlow<Session?>(null)
    override val sessionCompletionFlow = _sessionCompletion.asStateFlow()

    private val _sessionConsumption = MutableStateFlow<Session?>(null)
    override val sessionConsumptionFlow = _sessionConsumption.asStateFlow()

    override fun subscribeSessionCompletion(sessionId: String) {
        _sessionCompletion.tryEmit(null)
        pusher?.bind(
            channel = "$CHANNEL_CHARGING.$sessionId",
            event = EVENT_CHARGING_COMPLETED,
            onEvent = {
                val session = it.asSession()
                AppLog.i(TAG, "onReceiveSessionCompletion - ${session?.id}")
                _sessionCompletion.tryEmit(session)
                unsubscribeSessionConsumption(sessionId)
                unsubscribeSessionCompletion(sessionId)
                disconnectIfIdle()
            }
        )
    }

    override fun unsubscribeSessionCompletion(sessionId: String) {
        pusher?.unbind(
            channel = "$CHANNEL_CHARGING.$sessionId",
            event = EVENT_CHARGING_COMPLETED
        )
    }

///////////////////////////////////////////////////

    override fun subscribeConsumption(
        sessionId: String,
        onUpdate: (Session) -> Unit
    ) {
        pusher?.bind(
            channel = "$CHANNEL_CHARGING.$sessionId",
            event = EVENT_CHARGING,
            onEvent = { it.asSession()?.let(onUpdate) }
        )
    }

    override fun unsubscribeSessionConsumption(sessionId: String) {
        pusher?.unbind(
            channel = "$CHANNEL_CHARGING.$sessionId",
            event = EVENT_CHARGING
        )
    }

    override fun unsubscribeAll() {
        pusher?.unsubscribeAll()
    }
}

/**
 * Data
 */

private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

@Serializable
private data class SessionData(
    @SerialName("order") val session: SessionDto
)

private fun String.asSession(): Session? = try {
    json.decodeFromString<SessionData>(this).session.toDomain()
} catch (e: Exception) {
    AppLog.e("PusherManager", "can't read the session", e)
    null
}
