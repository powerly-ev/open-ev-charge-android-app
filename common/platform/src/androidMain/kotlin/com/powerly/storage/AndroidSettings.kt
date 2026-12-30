package com.powerly.storage

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.core.annotation.Single

@Single(binds = [Settings::class])
internal class AndroidSettings(context: Context) : Settings by SharedPreferencesSettings(
    context.getSharedPreferences("powerly_storage", Context.MODE_PRIVATE)
)
