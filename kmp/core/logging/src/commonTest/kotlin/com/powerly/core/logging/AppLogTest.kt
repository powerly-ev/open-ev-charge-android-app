package com.powerly.core.logging

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppLogTest {
    private val lines = mutableListOf<String>()

    private val defaultLevel = AppLog.minLevel
    private val defaultWriter = AppLog.writer

    @BeforeTest
    fun setUp() {
        AppLog.minLevel = LogLevel.VERBOSE
        AppLog.writer = { level, tag, message -> lines += "$level/$tag: $message" }
    }

    @AfterTest
    fun tearDown() {
        AppLog.minLevel = defaultLevel
        AppLog.mutedTags = emptySet()
        AppLog.writer = defaultWriter
    }

    @Test
    fun writesLevelTagAndMessage() {
        AppLog.i("Home", "loaded")
        assertEquals(listOf("INFO/Home: loaded"), lines)
    }

    @Test
    fun dropsLinesBelowMinLevel() {
        AppLog.minLevel = LogLevel.WARN
        AppLog.i("Home", "info")
        AppLog.w("Home", "warning")
        AppLog.e("Home", "error")
        assertEquals(listOf("WARN/Home: warning", "ERROR/Home: error"), lines)
    }

    @Test
    fun noneTurnsLoggingOff() {
        AppLog.minLevel = LogLevel.NONE
        AppLog.e("Home", "error")
        assertTrue(lines.isEmpty())
    }

    @Test
    fun dropsMutedTags() {
        AppLog.mutedTags = setOf("Ktor")
        AppLog.i("Ktor", "request")
        AppLog.i("Home", "loaded")
        assertEquals(listOf("INFO/Home: loaded"), lines)
    }

    @Test
    fun writesTheError() {
        AppLog.e("Home", "failed", IllegalStateException("no network"))
        assertTrue(lines.first().startsWith("ERROR/Home: failed"))
        assertTrue(lines.joinToString().contains("no network"))
    }

    @Test
    fun splitsLongMessages() {
        AppLog.i("Ktor", "a".repeat(AppLog.MAX_LENGTH + 1))
        assertEquals(2, lines.size)
    }
}
