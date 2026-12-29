package com.powerly.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppLinksTest {

    @Test
    fun readsTheStationOfALink() {
        assertEquals("ABC", AppLinks.powerSourceId("https://www.powerly.app/charging-point/?cp_id=ABC"))
        assertEquals("ABC", AppLinks.powerSourceId("https://powerly.app/charging-point?lang=en&cp_id=ABC#map"))
    }

    @Test
    fun ignoresLinksWithoutAStation() {
        assertNull(AppLinks.powerSourceId("https://www.powerly.app"))
        assertNull(AppLinks.powerSourceId("https://www.powerly.app/charging-point/?cp_id="))
        assertNull(AppLinks.powerSourceId("https://www.powerly.app/#?cp_id=ABC"))
    }
}
