package com.powerly.core.domain.util

import kotlin.math.abs

/** Above this, two decimals no longer fit in a Double. */
private const val MAX_ROUNDED = 1e13

/** Rounds half up to two decimals, on the decimal digits as printed, ex: `1.005` -> `1.01`. */
internal fun Double.roundTo2Decimals(): Double {
    if (isNaN() || abs(this) >= MAX_ROUNDED) return this

    val rounded = roundedDigits(2) / 100.0
    return if (this < 0) -rounded else rounded
}

/** Writes the number with 1 or 2 [decimals], rounded half up, ex: `1.005.toFixed(2)` -> `1.01`. */
fun Double.toFixed(decimals: Int): String {
    require(decimals in 1..2)
    if (isNaN() || abs(this) >= MAX_ROUNDED) return toString()

    val digits = roundedDigits(decimals).toString().padStart(decimals + 1, '0')
    val sign = if (this < 0) "-" else ""
    return sign + digits.dropLast(decimals) + "." + digits.takeLast(decimals)
}

/** The digits up to the last decimal kept, without the point or the sign, ex: `1.005` -> `101`. */
private fun Double.roundedDigits(decimals: Int): Long {
    val text = abs(this).toString().lowercase()
    val number = text.substringBefore('e')
    val exponent = text.substringAfter('e', "0").toInt()
    val digits = number.substringBefore('.') + number.substringAfter('.', "")
    // how many digits are left of the last decimal
    val kept = number.substringBefore('.').length + exponent + decimals
    if (kept < 0) return 0

    val padded = digits.padEnd(kept + 1, '0')
    val rounded = padded.take(kept).ifEmpty { "0" }.toLong()
    return if (padded[kept] >= '5') rounded + 1 else rounded
}
