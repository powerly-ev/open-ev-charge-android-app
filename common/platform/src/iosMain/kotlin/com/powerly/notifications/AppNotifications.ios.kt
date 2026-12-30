package com.powerly.notifications

import com.powerly.logging.AppLog
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSUUID
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionProvisional
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNNotificationTrigger
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.time.Duration
import kotlin.time.DurationUnit

actual val notificationsModule: Module = module {
    single<AppNotifications> { IosNotifications() }
}

private class IosNotifications : AppNotifications {

    private val center = UNUserNotificationCenter.currentNotificationCenter()

    override fun show(title: String, text: String, data: Map<String, String>) =
        add(NSUUID().UUIDString, title, text, trigger = null, data = data)

    override fun schedule(id: Int, delay: Duration, title: String, text: String) {
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
            timeInterval = delay.toDouble(DurationUnit.SECONDS),
            repeats = false
        )
        // provisional: delivered quietly until the user is asked for the permission
        val options = UNAuthorizationOptionAlert or
                UNAuthorizationOptionSound or
                UNAuthorizationOptionProvisional
        center.requestAuthorizationWithOptions(options) { granted, _ ->
            if (granted) add(reminderId(id), title, text, trigger)
        }
    }

    override fun cancel(id: Int) =
        center.removePendingNotificationRequestsWithIdentifiers(listOf(reminderId(id)))

    override fun clear() = center.removeAllDeliveredNotifications()

    private fun add(
        id: String,
        title: String,
        text: String,
        trigger: UNNotificationTrigger?,
        data: Map<String, String> = emptyMap()
    ) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(text)
            setUserInfo(data.toMap<Any?, Any?>())
            setSound(UNNotificationSound.defaultSound)
        }
        val request = UNNotificationRequest.requestWithIdentifier(id, content, trigger)
        center.addNotificationRequest(request) { error ->
            if (error != null) {
                AppLog.e("AppNotifications", "can't add the notification - ${error.localizedDescription}")
            }
        }
    }

    private fun reminderId(id: Int) = "reminder-$id"
}
