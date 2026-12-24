package com.barmajaa.munazzimmeemalef.presentation.calendar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HijriCalendarTest {
    @Test
    fun epochTimestampUsesUmmAlQuraDateAndRoundTrips() {
        val date = HijriDate(1389, 10, 22)

        assertEquals(date, hijriDateForTimestamp(0))
        assertEquals(0L, timestampForHijriDate(date.year, date.month, date.day))
        assertEquals(listOf("٢٢", "١٠", "١٣٨٩"), hijriDateDisplayParts(0))
        assertEquals("\u2066٢٢-١٠-١٣٨٩ هـ\u2069", formatHijriDate(0))
        assertEquals(0L, parseHijriDate(formatHijriDate(0)))
    }

    @Test
    fun hijriDateParserAcceptsArabicAndWesternDigits() {
        assertEquals(0L, parseHijriDate("٢٢-١٠-١٣٨٩ هـ"))
        assertEquals(0L, parseHijriDate("22-10-1389"))
        assertEquals(0L, parseHijriDate("1389-10-22"))
    }

    @Test
    fun invalidHijriDatesAreRejectedAndMonthsHaveLunarLengths() {
        assertNull(parseHijriDate("٣١-٠٢-١٤٤٦ هـ"))
        assertNull(parseHijriDate("٠١-١٣-١٤٤٦ هـ"))
        assertNull(parseHijriDate("١٣٨٩-١٠-٢١ هـ"))
        assertTrue(hijriDaysInMonth(1446, 9) in 29..30)
    }

    @Test
    fun monthGridStartsOnCorrectWeekdayForDatesBeforeUnixEpoch() {
        val firstDay = timestampForHijriDate(1389, 10, 1)!!
        val expectedOffset = (((firstDay / MILLIS_PER_DAY + 4) % 7 + 7) % 7).toInt()
        val slots = hijriMonthDaySlots(1389, 10)

        assertEquals(42, slots.size)
        assertEquals(expectedOffset, slots.indexOf(1))
        assertEquals((1..hijriDaysInMonth(1389, 10)).toList(), slots.filterNotNull())
    }
}