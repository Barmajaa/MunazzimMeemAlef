package com.barmajaa.munazzimmeemalef.presentation.calendar

import java.time.DateTimeException
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

private const val MILLIS_PER_DAY = 86_400_000L

internal actual fun hijriDateForTimestamp(timestamp: Long): HijriDate {
    val hijriDate = HijrahDate.from(LocalDate.ofEpochDay(timestamp / MILLIS_PER_DAY))
    return HijriDate(
        year = hijriDate.get(ChronoField.YEAR_OF_ERA),
        month = hijriDate.get(ChronoField.MONTH_OF_YEAR),
        day = hijriDate.get(ChronoField.DAY_OF_MONTH),
    )
}

internal actual fun timestampForHijriDate(year: Int, month: Int, day: Int): Long? = try {
    HijrahDate.of(year, month, day).toEpochDay() * MILLIS_PER_DAY
} catch (_: DateTimeException) {
    null
}

internal actual fun hijriDaysInMonth(year: Int, month: Int): Int = try {
    HijrahDate.of(year, month, 1).lengthOfMonth()
} catch (_: DateTimeException) {
    0
}