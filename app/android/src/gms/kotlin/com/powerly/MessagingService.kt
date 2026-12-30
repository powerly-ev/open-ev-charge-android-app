package com.powerly

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.powerly.shared.PushNotifications

/** Receives the push token, and the messages that arrive while the app is open. */
class MessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) = PushNotifications.onNewToken(token)

    override fun onMessageReceived(remoteMessage: RemoteMessage) =
        PushNotifications.onMessageReceived(
            title = remoteMessage.notification?.title ?: getString(R.string.app_name),
            body = remoteMessage.notification?.body.orEmpty(),
            data = remoteMessage.data
        )
}
