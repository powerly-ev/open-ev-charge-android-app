package com.powerly.shared

import com.powerly.core.managers.NotificationsManagerImpl
import com.powerly.core.managers.PushMessage
import com.powerly.logging.AppLog
import com.powerly.navigation.CONSTANTS.NOTIFICATION_TYPE
import com.powerly.navigation.DeepLink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatformTools

/** Passes what the Android and iOS apps receive from Firebase to the shared code. Needs Koin started. */
object PushNotifications {
    private const val TAG = "PushNotifications"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val manager: NotificationsManagerImpl?
        get() = KoinPlatformTools.defaultContext().getOrNull()?.get<NotificationsManagerImpl>()

    fun onNewToken(token: String) {
        AppLog.i(TAG, "onNewToken - $token")
        scope.launch { manager?.saveToken(token) }
    }

    /** Opens the station of a notification the user tapped. Null when it has none. */
    fun onNotificationOpened(powerSourceId: String?) {
        AppLog.i(TAG, "onNotificationOpened - $powerSourceId")
        if (!powerSourceId.isNullOrBlank()) DeepLink.openPowerSource(powerSourceId)
    }

    /** Shows a message received while the app is open. iOS shows these itself. */
    fun onMessageReceived(title: String, body: String, data: Map<String, String>) {
        val type = data[NOTIFICATION_TYPE].orEmpty()
        manager?.onMessageReceived(PushMessage(title = title, body = body, type = type))
    }
}
