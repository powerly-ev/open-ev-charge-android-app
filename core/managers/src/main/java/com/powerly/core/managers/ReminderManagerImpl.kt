package com.powerly.core.managers

import com.powerly.core.domain.manager.ReminderManager
import com.powerly.logging.AppLog
import com.powerly.notifications.AppNotifications
import com.powerly.resources.Res
import com.powerly.resources.app_name
import com.powerly.resources.reminder_message
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.Single
import kotlin.time.Duration.Companion.hours

/** Schedules the reminders as notifications of the device, so they show while the app is closed. */
@Single(binds = [ReminderManager::class])
internal class ReminderManagerImpl(
    private val notifications: AppNotifications
) : ReminderManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var scheduling: Job? = null

    override fun initRegistrationReminders() {
        AppLog.v(TAG, "initRegistrationReminders")
        scheduling?.cancel()
        scheduling = scope.launch {
            val title = getString(Res.string.app_name)
            val text = getString(Res.string.reminder_message)
            REMINDER_HOURS.forEach { hours ->
                notifications.schedule(id = hours, delay = hours.hours, title = title, text = text)
            }
        }
    }

    override fun cancelRegistrationReminders() {
        AppLog.v(TAG, "cancelRegistrationReminders")
        scheduling?.cancel()
        REMINDER_HOURS.forEach(notifications::cancel)
    }

    private companion object {
        const val TAG = "ReminderManager"
        val REMINDER_HOURS = listOf(1, 24, 48)
    }
}
