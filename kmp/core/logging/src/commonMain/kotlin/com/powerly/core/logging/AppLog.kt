package com.powerly.core.logging

import com.powerly.core.config.BuildInfo

/**
 * The logger the whole app writes to: `AppLog.i(TAG, "...")`.
 *
 * Writes to logcat on Android, the system log on iOS and the browser console on web.
 */
object AppLog {

    /** Lines below this level are dropped. Logging is off in release builds. */
    var minLevel: LogLevel = if (BuildInfo.DEBUG) LogLevel.VERBOSE else LogLevel.NONE

    /** Lines with these tags are dropped. */
    var mutedTags: Set<String> = emptySet()

    internal var writer: (level: LogLevel, tag: String, message: String) -> Unit = ::writeLog

    fun v(tag: String, message: String) = log(LogLevel.VERBOSE, tag, message)

    fun d(tag: String, message: String) = log(LogLevel.DEBUG, tag, message)

    fun i(tag: String, message: String) = log(LogLevel.INFO, tag, message)

    fun w(tag: String, message: String, error: Throwable? = null) =
        log(LogLevel.WARN, tag, message, error)

    fun e(tag: String, message: String, error: Throwable? = null) =
        log(LogLevel.ERROR, tag, message, error)

    /** Whether a line with this [level] and [tag] is written. */
    fun isEnabled(level: LogLevel, tag: String): Boolean =
        level != LogLevel.NONE && level >= minLevel && tag !in mutedTags

    private fun log(level: LogLevel, tag: String, message: String, error: Throwable? = null) {
        if (!isEnabled(level, tag)) return
        val text = if (error == null) message else "$message\n${error.stackTraceToString()}"
        // system logs cut long lines, so long messages are written in parts
        text.chunked(MAX_LENGTH).forEach { writer(level, tag, it) }
    }

    internal const val MAX_LENGTH = 1000
}

/** Writes one line to the platform's log. */
internal expect fun writeLog(level: LogLevel, tag: String, message: String)
