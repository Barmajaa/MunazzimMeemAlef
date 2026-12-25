package com.barmajaa.munazzimmeemalef.presentation.calendar

import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GregorianCalendarTest {
    @Test
    fun localDateTimeInputRoundTripsAndRejectsInvalidDates() {
        val timestamp = timestampForGregorianDateTime("2024-02-29 13:45")!!

        assertEquals("2024-02-29 13:45", formatGregorianDateTimeInput(timestamp, true))
        assertEquals("٢٠٢٤-٠٢-٢٩ ١٣:٤٥", formatGregorianDateTimeInput(timestamp, false))
        assertEquals(GregorianDate(2024, 2, 29), gregorianDateTimeForTimestamp(timestamp).date)
        assertEquals(timestamp, timestampForGregorianDateTime("٢٠٢٤-٠٢-٢٩ ١٣:٤٥"))
        assertNull(timestampForGregorianDateTime("2023-02-29 13:45"))
    }

    @Test
    fun monthGridContainsOnlyValidDatesAndStartsOnSunday() {
        val year = 2024
        val month = 2
        val slots = gregorianMonthDaySlots(year, month)

        assertEquals(42, slots.size)
        assertEquals(gregorianDayOfWeek(year, month, 1), slots.indexOf(1))
        assertEquals((1..29).toList(), slots.filterNotNull())
        assertEquals(29, gregorianDaysInMonth(year, month))
    }

    @Test
    fun monthAndDayNavigationClampAtMonthEnds() {
        assertEquals(GregorianDate(2024, 2, 29), shiftedMonth(GregorianDate(2024, 1, 31), 1))
        assertEquals(GregorianDate(2023, 12, 31), shiftedMonth(GregorianDate(2024, 1, 31), -1))
        assertEquals(GregorianDate(2024, 3, 1), shiftGregorianDate(GregorianDate(2024, 2, 29), 1))
    }

    @Test
    fun durationIsClippedToCalendarRangeIncludingRunningEntries() {
        val entries = listOf(
            TimeEntry("finished", "task-1", 100, 300, createdAt = 100),
            TimeEntry("running", "task-1", 250, createdAt = 250),
        )

        assertEquals(250L, timeEntryDurationInRange(entries, 200, 400, now = 450))
        assertEquals(0L, timeEntryDurationInRange(entries, 400, 200, now = 450))
    }
}