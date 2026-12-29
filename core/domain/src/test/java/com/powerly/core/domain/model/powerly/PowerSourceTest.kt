package com.powerly.core.domain.model.powerly

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PowerSourceTest {

    @Test
    fun calculatesDistanceInKilometers() {
        val source = PowerSource(latitude = 24.7136, longitude = 46.6753)
        assertEquals(845.1, source.distance(21.4858, 39.1925))
        assertEquals(845.1, source.distance())
        assertFalse(source.isNear)

        assertEquals(0.08, source.distance(24.7140, 46.6760))
        assertTrue(source.isNear)
    }

    @Test
    fun isAlwaysOpenWhenOpen24h7() {
        val source = PowerSource(_openTime = "00:00:00", _closeTime = "23:59:00")
        assertTrue(source.open24h7)
        assertTrue(source.isOpen)
        assertTrue(source.openTime.orEmpty().startsWith("12:00 "))
        assertTrue(source.closeTime.orEmpty().startsWith("11:59 "))
    }

    @Test
    fun isClosedWithoutTimes() {
        assertFalse(PowerSource().isOpen)
        assertEquals(null, PowerSource().openTime)
    }

    @Test
    fun chargingTimesFollowTheSessionLimit() {
        val source = PowerSource(priceUnit = PowerSource.UNIT_TIME, sessionLimit = 45)
        assertEquals(listOf(10, 20, 30, 40, 45), source.chargingTimes().map { it.minutes })
    }
}
