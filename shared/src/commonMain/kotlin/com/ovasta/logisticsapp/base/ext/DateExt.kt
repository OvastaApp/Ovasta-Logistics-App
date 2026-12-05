package com.ovasta.logisticsapp.base.ext

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

// The backend sends dates without an offset (e.g. delivery-orders "assigned_at") in Cairo time,
// and its day boundaries (the nightly wallet settlement, leave days) are Cairo's too
internal val SERVER_TIME_ZONE = TimeZone.of("Africa/Cairo")

// 31/10/2026
private val DISPLAY_DATE_FORMAT = LocalDate.Format {
    day(); char('/'); monthNumber(); char('/'); year()
}

// 02:05 PM, or 02:05 م with Arabic markers
private fun displayTimeFormat(am: String, pm: String) = LocalTime.Format {
    amPmHour(); char(':'); minute(); char(' '); amPmMarker(am, pm)
}

// Lets the time take its marker's direction inside the surrounding text: "PM" stays after the
// time in Arabic text, and "م" comes after it when read right to left
private fun String.isolated(): String = "⁨$this⁩"

/** Today's date in the device's time zone. */
@OptIn(ExperimentalTime::class)
fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

/** Today's date in Cairo, the backend's day. */
@OptIn(ExperimentalTime::class)
fun todayInCairo(): LocalDate = Clock.System.todayIn(SERVER_TIME_ZONE)

/** "31/10/2026". */
fun LocalDate.toDisplayDate(): String = format(DISPLAY_DATE_FORMAT)

/** "03:30 PM", or "03:30 م" when given the Arabic [am] / [pm] markers. */
fun LocalTime.toDisplayTime(am: String = "AM", pm: String = "PM"): String =
    format(displayTimeFormat(am, pm)).isolated()

/** The date and time in Cairo at [millis] since the epoch. */
@OptIn(ExperimentalTime::class)
fun cairoDateTimeAt(millis: Long): LocalDateTime =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(SERVER_TIME_ZONE)

/** This Cairo date and time as millis since the epoch. */
@OptIn(ExperimentalTime::class)
fun LocalDateTime.cairoEpochMillis(): Long = toInstant(SERVER_TIME_ZONE).toEpochMilliseconds()

/**
 * A server date ("2026-11-20") or date-time as "20/11/2026", or unchanged if it can't be read.
 * A date alone is shown as is, without moving it into the device's time zone.
 */
fun String.toDisplayDay(): String =
    runCatching { LocalDate.parse(trim()).toDisplayDate() }.getOrElse { toDisplayDate() }

/**
 * A server calendar day, such as a leave's "date_from", or null if it can't be read. Sent either
 * as "2026-12-15", or as that day's midnight in the server's own time zone, e.g.
 * "2026-12-14T20:00:00.000000Z" from a server at UTC+4. That midnight is always within 12 hours
 * of the day's UTC midnight, so it's rounded to the nearest UTC day: reading it in the device's
 * time zone instead could land on the day before.
 */
@OptIn(ExperimentalTime::class)
fun String.toServerDayOrNull(): LocalDate? =
    runCatching { LocalDate.parse(trim()) }.getOrNull()
        ?: toEpochMillisOrNull()?.let { millis ->
            Instant.fromEpochMilliseconds(millis + HALF_DAY_MILLIS).toLocalDateTime(TimeZone.UTC).date
        }

private const val HALF_DAY_MILLIS = 12 * 60 * 60 * 1000L

/**
 * Parses a server date string into epoch millis, or null if it can't be read.
 * Accepts ISO 8601 with or without fractional seconds / offset, and "yyyy-MM-dd HH:mm:ss".
 * Dates without an offset are read in the server's time zone, whatever the device's is.
 */
@OptIn(ExperimentalTime::class)
fun String.toEpochMillisOrNull(): Long? {
    // Drop the fraction (millis are enough); normalise "Z", "+0300" and the space separator
    val normalized = trim()
        .replace(' ', 'T')
        .replace(Regex("\\.\\d+"), "")
        .replace(Regex("Z$"), "+00:00")
        .replace(Regex("([+-]\\d{2})(\\d{2})$"), "$1:$2")

    return runCatching { Instant.parse(normalized) }
        .recoverCatching { LocalDateTime.parse(normalized).toInstant(SERVER_TIME_ZONE) }
        .getOrNull()
        ?.toEpochMilliseconds()
}

/**
 * Formats a server date's day as "31/10/2026" in the device's time zone, or returns it unchanged
 * if it can't be read. Uses Western digits, like the rest of the app's numbers.
 */
fun String.toDisplayDate(): String = toDeviceDateTime()?.date?.format(DISPLAY_DATE_FORMAT) ?: this

/**
 * Formats a server date's time as "02:05 PM" (or "02:05 م" given the Arabic [am] / [pm] markers)
 * in the device's time zone, or null if it can't be read.
 */
fun String.toDisplayTime(am: String = "AM", pm: String = "PM"): String? =
    toDeviceDateTime()?.time?.toDisplayTime(am, pm)

@OptIn(ExperimentalTime::class)
private fun String.toDeviceDateTime(): LocalDateTime? = toEpochMillisOrNull()?.let {
    Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.currentSystemDefault())
}

/** Milliseconds since the epoch, like `System.currentTimeMillis()`. */
@OptIn(ExperimentalTime::class)
fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()
