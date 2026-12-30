package com.powerly.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.powerly.logging.AppLog
import com.powerly.platform.R
import org.koin.core.module.Module
import org.koin.dsl.module
import java.util.UUID
import kotlin.time.Duration

actual val notificationsModule: Module = module {
    single<AppNotifications> { AndroidNotifications(get<Context>()) }
}

private const val TAG = "AppNotifications"
private const val EXTRA_TITLE = "title"
private const val EXTRA_TEXT = "text"

private const val PENDING_INTENT_FLAGS =
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

private enum class Channel(val id: String, val title: String) {
    MESSAGES(id = "powerly_notification_channel", title = "powerly_notification_channel"),
    REMINDERS(id = "delivery_channel", title = "Delivery")
}

private class AndroidNotifications(private val context: Context) : AppNotifications {

    private val alarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun show(title: String, text: String, data: Map<String, String>) =
        context.showNotification(Channel.MESSAGES, title, text, data)

    override fun schedule(id: Int, delay: Duration, title: String, text: String) {
        val intent = reminderIntent()
            .putExtra(EXTRA_TITLE, title)
            .putExtra(EXTRA_TEXT, text)
        val time = System.currentTimeMillis() + delay.inWholeMilliseconds
        alarmManager.set(AlarmManager.RTC_WAKEUP, time, pendingReminder(id, intent))
    }

    override fun cancel(id: Int) = alarmManager.cancel(pendingReminder(id, reminderIntent()))

    override fun clear() = context.notificationManager.cancelAll()

    private fun reminderIntent() = Intent(context, ReminderReceiver::class.java)

    private fun pendingReminder(id: Int, intent: Intent): PendingIntent =
        PendingIntent.getBroadcast(context, id, intent, PENDING_INTENT_FLAGS)
}

/** Shows a scheduled notification when its alarm fires. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        context.showNotification(
            channel = Channel.REMINDERS,
            title = intent.getStringExtra(EXTRA_TITLE).orEmpty(),
            text = intent.getStringExtra(EXTRA_TEXT).orEmpty()
        )
    }
}

private val Context.notificationManager: NotificationManager
    get() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

private fun Context.showNotification(
    channel: Channel,
    title: String,
    text: String,
    data: Map<String, String> = emptyMap()
) {
    createChannel(channel)
    val id = UUID.randomUUID().hashCode()
    val bigText = NotificationCompat.BigTextStyle()
        .setBigContentTitle(title)
        .bigText(text)
    val notification = NotificationCompat.Builder(this, channel.id)
        .setSmallIcon(R.drawable.notifications_icon)
        .setColor(ContextCompat.getColor(this, R.color.notification_icon_bg))
        .setStyle(bigText)
        .setContentTitle(title)
        .setContentText(text)
        .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
        .setAutoCancel(true)
        .setContentIntent(openAppIntent(id, data))
        .build()
    try {
        notificationManager.notify(id, notification)
    } catch (e: SecurityException) {
        AppLog.e(TAG, "can't show the notification", e)
    }
}

/** Brings the app to the front on its current screen, or starts it. [id] keeps each notification's [data] apart. */
private fun Context.openAppIntent(id: Int, data: Map<String, String>): PendingIntent? {
    val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return null
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    data.forEach { (key, value) -> intent.putExtra(key, value) }
    return PendingIntent.getActivity(this, id, intent, PENDING_INTENT_FLAGS)
}

private fun Context.createChannel(channel: Channel) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val notificationChannel = NotificationChannel(
        channel.id,
        channel.title,
        NotificationManager.IMPORTANCE_HIGH
    ).apply {
        enableLights(true)
        vibrationPattern = longArrayOf(0, 1000, 500, 1000)
        enableVibration(true)
    }
    notificationManager.createNotificationChannel(notificationChannel)
}
