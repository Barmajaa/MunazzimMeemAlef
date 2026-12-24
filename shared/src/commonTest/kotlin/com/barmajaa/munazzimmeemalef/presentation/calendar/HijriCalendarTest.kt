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
        assertEquals("١٣٨٩-١٠-٢٢ هـ", formatHijriDate(0))
    }

    @Test
    fun hijriDateParserAcceptsArabicAndWesternDigits() {
        assertEquals(0L, parseHijriDate("١٣٨٩-١٠-٢٢ هـ"))
        assertEquals(0L, parseHijriDate("1389-10-22"))
    }

    @Test
    fun invalidHijriDatesAreRejectedAndMonthsHaveLunarLengths() {
        assertNull(parseHijriDate("١٤٤٦-٠٢-٣١ هـ"))
        assertNull(parseHijriDate("١٤٤٦-١٣-٠١ هـ"))
        assertTrue(hijriDaysInMonth(1446, 9) in 29..30)
    }
}