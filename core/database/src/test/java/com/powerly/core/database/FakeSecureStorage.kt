package com.powerly.core.database

import com.powerly.storage.SecureStorage

internal class FakeSecureStorage : SecureStorage {
    val values = mutableMapOf<String, String>()
    var failOnSet = false

    override fun get(key: String): String? = values[key]

    override fun set(key: String, value: String) {
        if (failOnSet) error("can't save")
        values[key] = value
    }

    override fun remove(key: String) {
        values.remove(key)
    }
}
