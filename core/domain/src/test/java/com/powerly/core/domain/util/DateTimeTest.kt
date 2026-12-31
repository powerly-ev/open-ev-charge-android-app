package com.powerly.core.domain.util

import com.powerly.platform.localizedAmPm
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class DateTimeTest {
    private val riyadh = TimeZone.of("+03:00")

    @Test
    fun formatsServerDatesInLocalTime() {
        val date = "2024-09-05 22:07:09"
        assertEquals("Sep 06 1:07 AM", date.toLocalTime(DateStyle.DATE_TIME, riyadh))
        assertEquals("2024-09-06", date.toLocalTime(DateStyle.DATE, riyadh))
        assertEquals("1:07 AM", date.toLocalTime(DateStyle.TIME, riyadh))
    }

    @Test
    fun keepsTextThatIsNotAServerDate() {
        assertEquals("", "".toLocalTime(DateStyle.DATE, riyadh))
        assertEquals("tomorrow", "tomorrow".toLocalTime(DateStyle.DATE, riyadh))
    }

    @Test
    fun takesTheDateOfIsoTimestamps() {
        assertEquals("2024-09-05", "2024-09-05T22:07:09.123456Z".toIsoDate())
        assertEquals("yesterday", "yesterday".toIsoDate())
    }

    @Test
    fun convertsTo12hTime() {
        assertEquals("08:00 " + localizedAmPm(isPm = false), "05:00:00".to12hTime(riyadh))
        assertEquals("12:30 " + localizedAmPm(isPm = false), "21:30:00".to12hTime(riyadh))
        assertEquals("12:05 " + localizedAmPm(isPm = true), "9:05:00".to12hTime(riyadh))
        assertEquals("09:00 " + localizedAmPm(isPm = true), "02:00:00".to12hTime(TimeZone.of("-05:00")))
        assertNull("noon".to12hTime(riyadh))
    }

    @Test
    fun amAndPmMarkersDiffer() {
        assertTrue(localizedAmPm(isPm = false).isNotBlank())
        assertTrue(localizedAmPm(isPm = false) != localizedAmPm(isPm = true))
    }

    @Test
    fun opensBetweenDaytimeHours() {
        // 08:00 to 23:00 in Riyadh
        assertTrue(isOpen("05:00:00", "20:00:00", at = "09:00:00"))
        assertFalse(isOpen("05:00:00", "20:00:00", at = "08:00:00"))
        assertFalse(isOpen("05:00:00", "20:00:00", at = "02:00:00"))
        assertFalse(isOpen("05:00:00", "20:00:00", at = "23:30:00"))
    }

    @Test
    fun overnightHoursOnlyCountTheTimeBeforeClosing() {
        // 08:00 to 04:00 in Riyadh
        assertTrue(isOpen("05:00:00", "01:00:00", at = "03:30:00"))
        assertFalse(isOpen("05:00:00", "01:00:00", at = "12:00:00"))
    }

    /** [at] is the time in Riyadh. */
    private fun isOpen(open: String, close: String, at: String) =
        isOpenBetween(open, close, Instant.parse("2024-09-05T$at+03:00"), riyadh)
}
