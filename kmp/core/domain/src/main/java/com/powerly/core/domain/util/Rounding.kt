package com.powerly.core.domain.util

import kotlin.math.abs

/** Above this, two decimals no longer fit in a Double. */
private const val MAX_ROUNDED = 1e13

/** Rounds half up to two decimals, on the decimal digits as printed, ex: `1.005` -> `1.01`. */
internal fun Double.roundTo2Decimals(): Double {
    if (isNaN() || abs(this) >= MAX_ROUNDED) return this

    val text = abs(this).toString().lowercase()
    val number = text.substringBefore('e')
    val exponent = text.substringAfter('e', "0").toInt()
    val digits = number.substringBefore('.') + number.substringAfter('.', "")
    // how many digits are left of the second decimal
    val kept = number.substringBefore('.').length + exponent + 2
    if (kept < 0) return 0.0

    val padded = digits.padEnd(kept + 1, '0')
    var hundredths = padded.take(kept).ifEmpty { "0" }.toLong()
    if (padded[kept] >= '5') hundredths++
    val rounded = hundredths / 100.0
    return if (this < 0) -rounded else rounded
}
