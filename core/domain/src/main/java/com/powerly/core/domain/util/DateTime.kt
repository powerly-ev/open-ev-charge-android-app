package com.powerly.core.domain.util

import com.powerly.platform.localizedAmPm
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

/** How a date from the server is shown. */
enum class DateStyle {
    /** ex: `2024-09-06` */
    DATE,

    /** ex: `1:07 AM` */
    TIME,

    /** ex: `Sep 06 1:07 AM` */
    DATE_TIME,
}

/** The server's `yyyy-MM-dd HH:mm:ss`. */
private val serverFormat = LocalDateTime.Format {
    date(LocalDate.Formats.ISO)
    char(' ')
    hour()
    char(':')
    minute()
    char(':')
    second()
}

private const val SERVER_FORMAT_LENGTH = 19

private val timeFormat = LocalTime.Format {
    amPmHour(Padding.NONE)
    char(':')
    minute()
    char(' ')
    amPmMarker("AM", "PM")
}

private val dateTimeFormat = LocalDateTime.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day()
    char(' ')
    time(timeFormat)
}

private val hourMinuteFormat = LocalTime.Format {
    amPmHour()
    char(':')
    minute()
}

/**
 * Converts a UTC server date to [zone] and formats it with [style].
 * Returns the text unchanged if it isn't a server date.
 */
internal fun String.toLocalTime(
    style: DateStyle,
    zone: TimeZone = TimeZoneContext.System.currentTimeZone()
): String {
    val utc = serverFormat.parseOrNull(take(SERVER_FORMAT_LENGTH)) ?: return this
    val local = utc.toInstant(TimeZone.UTC).toLocalDateTime(zone)
    return when (style) {
        DateStyle.DATE -> local.date.toString()
        DateStyle.TIME -> timeFormat.format(local.time)
        DateStyle.DATE_TIME -> dateTimeFormat.format(local)
    }
}

/** The date part of an ISO timestamp, ex: `2024-09-05`, or the text unchanged if it isn't one. */
internal fun String.toIsoDate(): String =
    Instant.parseOrNull(this)?.toLocalDateTime(TimeZone.UTC)?.date?.toString() ?: this

/** Seconds since midnight of a `HH:mm:ss` time, or null if the text isn't one. */
internal fun String.toSecondsOfDay(): Int? {
    val parts = trim().split(':')
    if (parts.size < 3) return null
    val hours = parts[0].toIntOrNull() ?: return null
    val minutes = parts[1].toIntOrNull() ?: return null
    val seconds = parts[2].takeWhile { it.isDigit() }.toIntOrNull() ?: return null
    return hours * 3600 + minutes * 60 + seconds
}

/**
 * Converts a UTC `HH:mm:ss` time to [zone], ex: `09:30 AM`.
 * The AM/PM marker is in the current language.
 */
internal fun String.to12hTime(zone: TimeZone = TimeZoneContext.System.currentTimeZone()): String? {
    val seconds = toSecondsOfDay() ?: return null
    val time = Instant.fromEpochSeconds(seconds.toLong()).toLocalDateTime(zone).time
    return hourMinuteFormat.format(time) + " " + localizedAmPm(isPm = time.hour >= 12)
}

/**
 * Whether [now] is between two UTC `HH:mm:ss` times. When [open] is later than [close],
 * only the time before [close] counts as open.
 */
internal fun isOpenBetween(
    open: String,
    close: String,
    now: Instant = Clock.System.now(),
    zone: TimeZone = TimeZoneContext.System.currentTimeZone()
): Boolean {
    val openSeconds = open.toSecondsOfDay() ?: return false
    val closeSeconds = close.toSecondsOfDay() ?: return false
    val localTime = now.toLocalDateTime(zone).time
    val current = LocalDateTime(LocalDate(1970, 1, 1), localTime)
        .toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE)
        .epochSeconds

    return if (openSeconds < closeSeconds) current in (openSeconds + 1L)..<closeSeconds.toLong()
    else openSeconds > closeSeconds && current < closeSeconds
}
