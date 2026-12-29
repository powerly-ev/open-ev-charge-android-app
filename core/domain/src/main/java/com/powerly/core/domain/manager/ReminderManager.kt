package com.powerly.core.domain.manager

/** Reminders to complete the registration, shown 1, 24 and 48 hours after the first launch. */
interface ReminderManager {

    fun initRegistrationReminders()

    fun cancelRegistrationReminders()
}
