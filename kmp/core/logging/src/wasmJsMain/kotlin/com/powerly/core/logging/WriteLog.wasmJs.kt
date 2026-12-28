@file:OptIn(ExperimentalWasmJsInterop::class)

package com.powerly.core.logging

private fun consoleDebug(message: String): Unit = js("console.debug(message)")
private fun consoleInfo(message: String): Unit = js("console.info(message)")
private fun consoleWarn(message: String): Unit = js("console.warn(message)")
private fun consoleError(message: String): Unit = js("console.error(message)")

internal actual fun writeLog(level: LogLevel, tag: String, message: String) {
    val line = "$tag: $message"
    when (level) {
        LogLevel.VERBOSE, LogLevel.DEBUG -> consoleDebug(line)
        LogLevel.INFO -> consoleInfo(line)
        LogLevel.WARN -> consoleWarn(line)
        LogLevel.ERROR -> consoleError(line)
        LogLevel.NONE -> Unit
    }
}
