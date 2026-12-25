package com.barmajaa.munazzimmeemalef.presentation.components

import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import kotlin.test.Test
import kotlin.test.assertEquals

class AppTextTest {
    @Test
    fun translatesInterfaceLabelsIntoEnglish() {
        assertEquals("Tasks", localizedAppText("المهام", AppLanguage.English))
        assertEquals("In progress", localizedAppText("قيد التنفيذ", AppLanguage.English))
        assertEquals("Task", localizedAppText("مهمة", AppLanguage.English))
        assertEquals("Idea", localizedAppText("فكرة", AppLanguage.English))
        assertEquals("Career opportunity", localizedAppText("فرصة مهنية", AppLanguage.English))
        assertEquals("Company", localizedAppText("شركة", AppLanguage.English))
    }

    @Test
    fun localizesDynamicCountsAndDigits() {
        assertEquals("1 unread notification", localizedAppText("١ إشعار غير مقروء", AppLanguage.English))
        assertEquals("3 of 12 tasks", localizedAppText("٣ من ١٢ مهام", AppLanguage.English))
    }

    @Test
    fun preservesArabicAndUntranslatedUserContent() {
        assertEquals("المهام", localizedAppText("المهام", AppLanguage.Arabic))
        assertEquals("Build my own planner", localizedAppText("Build my own planner", AppLanguage.English))
    }

    @Test
    fun normalizesSavedUserContentDigitsByLanguage() {
        assertEquals("المهمة رقم ١٢٣", localizedAppText("المهمة رقم 123", AppLanguage.Arabic))
        assertEquals("Task 123", localizedAppText("Task ١٢٣", AppLanguage.English))
    }
}