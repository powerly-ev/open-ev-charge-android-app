package com.powerly.storage

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.core.module.Module
import org.koin.dsl.module

actual val storageModule: Module = module {
    single<Settings> {
        SharedPreferencesSettings(
            get<Context>().getSharedPreferences("powerly_storage", Context.MODE_PRIVATE)
        )
    }
    single<SecureStorage> { EncryptedStorage(get<Settings>()) }
}
