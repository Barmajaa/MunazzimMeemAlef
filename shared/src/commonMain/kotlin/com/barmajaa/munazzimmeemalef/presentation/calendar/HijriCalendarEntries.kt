package com.barmajaa.munazzimmeemalef.presentation.calendar

import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.Task

internal enum class HijriCalendarEntryKind(val label: String) {
    TaskDue("موعد مهمة"),
    JobApplication("تاريخ تقديم"),
    JobFollowUp("موعد متابعة"),
}

internal data class HijriCalendarEntry(
    val timestamp: Long,
    val title: String,
    val kind: HijriCalendarEntryKind,
)

internal fun buildHijriCalendarEntries(tasks: List<Task>, jobs: List<Job>): List<HijriCalendarEntry> = buildList {
    tasks.forEach { task ->
        task.dueAt?.let { dueAt ->
            add(HijriCalendarEntry(dueAt, task.title, HijriCalendarEntryKind.TaskDue))
        }
    }
    jobs.forEach { job ->
        job.appliedAt?.let { appliedAt ->
            add(HijriCalendarEntry(appliedAt, job.title, HijriCalendarEntryKind.JobApplication))
        }
        job.followUpAt?.let { followUpAt ->
            add(HijriCalendarEntry(followUpAt, job.title, HijriCalendarEntryKind.JobFollowUp))
        }
    }
}.sortedWith(compareBy<HijriCalendarEntry> { it.timestamp }.thenBy { it.title })

internal fun hijriCalendarEntriesOnDay(
    entries: List<HijriCalendarEntry>,
    dayTimestamp: Long,
): List<HijriCalendarEntry> {
    val selectedDay = startOfHijriDay(dayTimestamp)
    return entries.filter { startOfHijriDay(it.timestamp) == selectedDay }
}