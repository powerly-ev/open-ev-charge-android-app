@file:OptIn(ExperimentalSettingsImplementation::class)

package com.powerly.storage

import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import com.russhwolf.settings.Settings
import org.koin.core.annotation.Single

/**
 * Keeps values in the Keychain. The Keychain outlives an uninstallation, so the first run after an
 * installation clears it.
 */
@Single(binds = [SecureStorage::class])
internal class KeychainStorage(settings: Settings) : SecureStorage {
    private val keychain = KeychainSettings(service = "com.powerly.storage")

    init {
        if (!settings.hasKey(INSTALLED_KEY)) {
            keychain.clear()
            settings.putBoolean(INSTALLED_KEY, true)
        }
    }

    // reading fails while the device is locked
    override fun get(key: String): String? =
        runCatching { keychain.getStringOrNull(key) }.getOrNull()

    override fun set(key: String, value: String) = keychain.putString(key, value)

    override fun remove(key: String) = keychain.remove(key)

    private companion object {
        const val INSTALLED_KEY = "keychain_ready"
    }
}
