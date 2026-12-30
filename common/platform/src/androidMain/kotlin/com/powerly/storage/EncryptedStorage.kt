package com.powerly.storage

import com.russhwolf.settings.Settings
import org.koin.core.annotation.Single

/** Keeps encrypted values in [settings]. */
@Single(binds = [SecureStorage::class])
internal class EncryptedStorage(private val settings: Settings) : SecureStorage {
    private val encryption by lazy { TokenEncryption() }

    override fun get(key: String): String? =
        settings.getStringOrNull(key)?.let { encryption.decrypt(it) }

    override fun set(key: String, value: String) =
        settings.putString(key, encryption.encrypt(value))

    override fun remove(key: String) = settings.remove(key)
}
