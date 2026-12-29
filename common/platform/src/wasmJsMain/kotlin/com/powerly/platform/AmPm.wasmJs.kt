@file:OptIn(ExperimentalWasmJsInterop::class)

package com.powerly.platform

private fun dayPeriod(hour: Int): String =
    js("new Intl.DateTimeFormat(undefined, { hour: 'numeric', hour12: true }).formatToParts(new Date(2000, 0, 1, hour)).find(part => part.type === 'dayPeriod').value")

actual fun localizedAmPm(isPm: Boolean): String = dayPeriod(if (isPm) 13 else 1)
