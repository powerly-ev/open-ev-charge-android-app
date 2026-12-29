package com.powerly.platform

import platform.Foundation.NSDateFormatter

actual fun localizedAmPm(isPm: Boolean): String {
    val formatter = NSDateFormatter()
    return (if (isPm) formatter.PMSymbol else formatter.AMSymbol).orEmpty()
}
