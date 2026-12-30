package com.powerly.core.managers

import com.powerly.core.database.StorageManager
import com.powerly.core.domain.manager.NotificationsManager
import com.powerly.core.domain.repository.AppRepository
import com.powerly.logging.AppLog
import com.powerly.notifications.AppNotifications
import org.koin.core.annotation.Single

@Single(binds = [NotificationsManager::class])
class NotificationsManagerImpl(
    private val notifications: AppNotifications,
    private val storageManager: StorageManager,
    private val appRepository: AppRepository
) : NotificationsManager {

    /** Shows a push message received while the app is open. */
    fun onMessageReceived(pushMessage: PushMessage) {
        AppLog.i(TAG, "pushMessage - $pushMessage")
        notifications.show(
            title = pushMessage.title,
            text = pushMessage.body,
            data = pushMessage.data
        )
    }

    /** Stores the push token, and sends it to the server when the user is logged in. */
    suspend fun saveToken(token: String) {
        AppLog.i(TAG, "saveMessagingToken - $token")
        // store token locally
        storageManager.setMessagingToken(token)
        // update token at server
        if (storageManager.isLoggedIn()) {
            appRepository.updateDevice()
        }
    }

    override fun clearNotifications() = notifications.clear()

    companion object {
        private const val TAG = "NotificationsManager"
    }
}

data class PushMessage(
    val title: String,
    val body: String,
    val type: String,
    val data: Map<String, String> = emptyMap()
)
