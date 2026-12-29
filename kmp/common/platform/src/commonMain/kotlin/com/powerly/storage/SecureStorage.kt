package com.powerly.storage

/**
 * Stores secrets: encrypted with the Android Keystore, in the iOS Keychain, and in the browser's
 * local storage on web, where they are not encrypted.
 */
interface SecureStorage {
    /** Returns the value of [key], or null when it is missing or can't be read. */
    fun get(key: String): String?
    fun set(key: String, value: String)
    fun remove(key: String)
}
