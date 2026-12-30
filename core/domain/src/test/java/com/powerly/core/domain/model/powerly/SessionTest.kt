package com.powerly.core.domain.model.powerly

import kotlin.test.Test
import kotlin.test.assertEquals

class SessionTest {
    private val timed = PowerSource(priceUnit = PowerSource.UNIT_TIME, price = 0.35)

    @Test
    fun roundsTheChargingPrice() {
        assertEquals(0.51, Session(chargePoint = timed, chargingSessionTime = 1.45).chargingPrice())
    }

    @Test
    fun formatsTheQuantityOfTimedSessions() {
        val session = Session(chargePoint = timed, quantity = "61.5")
        assertEquals("1 h 1 m 30 s", session.formatedQuantity("h", "m", "s"))
    }

    @Test
    fun usesTheSessionLimitForFullCharges() {
        val session = Session(quantityRequested = "FULL", chargePoint = timed.copy(sessionLimit = 60))
        assertEquals(3600, session.chargingTime())
    }
}
