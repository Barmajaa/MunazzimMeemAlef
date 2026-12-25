package com.barmajaa.munazzimmeemalef.presentation.components

import kotlin.test.Test
import kotlin.test.assertEquals

class EasternDigitsTest {
    @Test
    fun convertsWesternAndPersianDigitsToEasternArabicDigits() {
        assertEquals("١٢٣٤٥٦٧٨٩٠", "1234567890".toEasternDigits())
        assertEquals("١٢٣٤٥", "۱۲۳۴۵".toEasternDigits())
        assertEquals("٤٥", 45.toEasternDigits())
        assertEquals("12345", "١٢٣٤٥".toWesternDigits())
    }
}
