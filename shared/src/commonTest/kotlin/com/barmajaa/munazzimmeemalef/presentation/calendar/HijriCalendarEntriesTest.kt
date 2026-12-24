package com.barmajaa.munazzimmeemalef.presentation.calendar

import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.Task
import kotlin.test.Test
import kotlin.test.assertEquals

class HijriCalendarEntriesTest {
    @Test
    fun calendarIncludesTaskDueApplicationAndFollowUpDates() {
        val task = Task(
            id = "task",
            title = "تسليم المهمة",
            dueAt = 0,
            createdAt = 0,
            updatedAt = 0,
        )
        val job = Job(
            id = "job",
            title = "مصمم منتجات",
            appliedAt = 30_000,
            followUpAt = MILLIS_PER_DAY + 30_000,
            createdAt = 0,
            updatedAt = 0,
        )
        val entries = buildHijriCalendarEntries(listOf(task), listOf(job))

        assertEquals(3, entries.size)
        assertEquals(
            setOf(HijriCalendarEntryKind.TaskDue, HijriCalendarEntryKind.JobApplication),
            hijriCalendarEntriesOnDay(entries, 50_000).map { it.kind }.toSet(),
        )
        assertEquals(
            listOf(HijriCalendarEntryKind.JobFollowUp),
            hijriCalendarEntriesOnDay(entries, MILLIS_PER_DAY).map { it.kind },
        )
    }
}