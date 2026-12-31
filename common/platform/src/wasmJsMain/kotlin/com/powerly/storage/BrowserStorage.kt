package com.powerly.storage

import com.russhwolf.settings.Settings
import org.koin.core.annotation.Single

@Single(binds = [SecureStorage::class])
internal class BrowserStorage(private val settings: Settings) : SecureStorage {
    override fun get(key: String): String? = settings.getStringOrNull(key)
    override fun set(key: String, value: String) = settings.putString(key, value)
    override fun remove(key: String) = settings.remove(key)
}
