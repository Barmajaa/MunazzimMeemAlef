package com.barmajaa.munazzimmeemalef.presentation.calendar

import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry

internal data class GregorianDate(
    val year: Int,
    val month: Int,
    val day: Int,
)

internal data class GregorianDateTime(
    val date: GregorianDate,
    val hour: Int,
    val minute: Int,
)

internal expect fun gregorianDateTimeForTimestamp(timestamp: Long): GregorianDateTime

internal expect fun timestampForGregorianDate(year: Int, month: Int, day: Int): Long?

internal expect fun timestampForGregorianDateTime(value: String): Long?

internal expect fun formatGregorianDateTimeInput(timestamp: Long, isEnglish: Boolean): String

internal expect fun gregorianDaysInMonth(year: Int, month: Int): Int

internal expect fun gregorianDayOfWeek(year: Int, month: Int, day: Int): Int

internal expect fun shiftGregorianDate(date: GregorianDate, days: Int): GregorianDate?

internal fun startOfLocalDay(timestamp: Long): Long {
    val date = gregorianDateTimeForTimestamp(timestamp).date
    return timestampForGregorianDate(date.year, date.month, date.day) ?: timestamp
}

internal fun gregorianMonthDaySlots(year: Int, month: Int): List<Int?> {
    val daysInMonth = gregorianDaysInMonth(year, month)
    if (daysInMonth <= 0) return emptyList()
    val firstDayOffset = gregorianDayOfWeek(year, month, 1)
    return List(42) { index ->
        (index - firstDayOffset + 1).takeIf { it in 1..daysInMonth }
    }
}

internal fun shiftedMonth(date: GregorianDate, months: Int): GregorianDate? {
    val monthIndex = date.year * 12 + date.month - 1 + months
    val year = if (monthIndex >= 0) monthIndex / 12 else (monthIndex - 11) / 12
    val month = monthIndex - year * 12 + 1
    val daysInMonth = gregorianDaysInMonth(year, month)
    if (daysInMonth == 0) return null
    return GregorianDate(year, month, date.day.coerceAtMost(daysInMonth))
}

internal fun timeEntryDurationInRange(
    entries: List<TimeEntry>,
    rangeStart: Long,
    rangeEnd: Long,
    now: Long,
): Long {
    if (rangeEnd <= rangeStart) return 0L
    return entries.sumOf { entry ->
        val entryEnd = (entry.endedAt ?: now).coerceAtLeast(entry.startedAt)
        (minOf(entryEnd, rangeEnd) - maxOf(entry.startedAt, rangeStart)).coerceAtLeast(0L)
    }
}