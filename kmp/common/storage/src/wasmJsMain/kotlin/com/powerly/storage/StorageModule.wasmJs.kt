package com.powerly.storage

import com.russhwolf.settings.Settings
import com.russhwolf.settings.StorageSettings
import org.koin.core.module.Module
import org.koin.dsl.module

actual val storageModule: Module = module {
    single<Settings> { StorageSettings() }
    single<SecureStorage> { BrowserStorage(get<Settings>()) }
}

private class BrowserStorage(private val settings: Settings) : SecureStorage {
    override fun get(key: String): String? = settings.getStringOrNull(key)
    override fun set(key: String, value: String) = settings.putString(key, value)
    override fun remove(key: String) = settings.remove(key)
}
