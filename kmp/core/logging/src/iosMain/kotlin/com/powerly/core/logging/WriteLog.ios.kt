package com.powerly.core.logging

import platform.Foundation.NSLog

internal actual fun writeLog(level: LogLevel, tag: String, message: String) {
    // NSLog reads its text as a format, so % is escaped
    NSLog("${level.name.first()}/$tag: $message".replace("%", "%%"))
}
