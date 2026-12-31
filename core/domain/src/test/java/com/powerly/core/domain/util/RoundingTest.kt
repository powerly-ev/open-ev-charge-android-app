package com.powerly.core.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals

class RoundingTest {

    // expected values are the results of Java's String.format("%.2f")
    @Test
    fun roundsHalfUp() {
        mapOf(
            0.0 to 0.0,
            1.005 to 1.01,
            2.675 to 2.68,
            0.125 to 0.13,
            0.005 to 0.01,
            0.0049 to 0.0,
            0.0001 to 0.0,
            -1.005 to -1.01,
            12.345 to 12.35,
            99.995 to 100.0,
            100.0 to 100.0,
            3.0000000000000004 to 3.0,
            12345678.905 to 12345678.91,
        ).forEach { (value, expected) ->
            assertEquals(expected, value.roundTo2Decimals(), "rounding $value")
        }
    }

    // expected values are the results of Java's String.format
    @Test
    fun writesFixedDecimals() {
        assertEquals("0.00", 0.0.toFixed(2))
        assertEquals("1.01", 1.005.toFixed(2))
        assertEquals("0.05", 0.05.toFixed(2))
        assertEquals("-1.50", (-1.5).toFixed(2))
        assertEquals("12345678.91", 12345678.905.toFixed(2))
        assertEquals("4.0", 4.0.toFixed(1))
        assertEquals("4.3", 4.25.toFixed(1))
        assertEquals("0.0", 0.0004.toFixed(1))
        assertEquals("10.0", 9.95.toFixed(1))
    }
}
