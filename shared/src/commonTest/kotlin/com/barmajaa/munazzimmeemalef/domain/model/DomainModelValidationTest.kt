package com.barmajaa.munazzimmeemalef.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DomainModelValidationTest {
    @Test
    fun taskRequiresNonBlankTitleAndChronologicalTimestamps() {
        assertFailsWith<IllegalArgumentException> {
            Task(id = "task-1", title = "  ", createdAt = 1, updatedAt = 1)
        }
        assertFailsWith<IllegalArgumentException> {
            Task(id = "task-1", title = "Plan", createdAt = 2, updatedAt = 1)
        }
        assertFailsWith<IllegalArgumentException> {
            Task(id = "task-1", title = "Plan", companyId = " ", createdAt = 1, updatedAt = 1)
        }
    }

    @Test
    fun ideaRequiresNonBlankTitleAndChronologicalTimestamps() {
        assertFailsWith<IllegalArgumentException> {
            Idea(id = "idea-1", title = "  ", createdAt = 1, updatedAt = 1)
        }
        assertFailsWith<IllegalArgumentException> {
            Idea(id = "idea-1", title = "Concept", createdAt = 2, updatedAt = 1)
        }
    }

    @Test
    fun companyRequiresNameAndValidTimestamps() {
        assertFailsWith<IllegalArgumentException> {
            Company(id = "company-1", name = "", createdAt = 1, updatedAt = 1)
        }
        assertFailsWith<IllegalArgumentException> {
            Company(id = "company-1", name = "Acme", createdAt = -1, updatedAt = 1)
        }
    }

    @Test
    fun jobRequiresNonBlankTitleAndChronologicalTimestamps() {
        assertFailsWith<IllegalArgumentException> {
            Job(id = "job-1", title = "  ", createdAt = 1, updatedAt = 1)
        }
        assertFailsWith<IllegalArgumentException> {
            Job(id = "job-1", title = "Designer", createdAt = 2, updatedAt = 1)
        }
        assertFailsWith<IllegalArgumentException> {
            Job(id = "job-1", title = "Designer", companyId = " ", createdAt = 1, updatedAt = 1)
        }
    }

    @Test
    fun timeEntryCannotEndBeforeItStarts() {
        assertFailsWith<IllegalArgumentException> {
            TimeEntry(id = "entry-1", taskId = "task-1", startedAt = 10, endedAt = 9, createdAt = 10)
        }
        assertFailsWith<IllegalArgumentException> {
            TimeEntry(id = "entry-1", taskId = " ", startedAt = 10, createdAt = 10)
        }
    }

    @Test
    fun appSettingRequiresNonBlankKeyAndNonNegativeTimestamp() {
        assertFailsWith<IllegalArgumentException> {
            AppSetting(key = " ", value = "dark", updatedAt = 1)
        }
        assertFailsWith<IllegalArgumentException> {
            AppSetting(key = "theme_mode", value = "dark", updatedAt = -1)
        }
    }

    @Test
    fun notificationReadTimeCannotPrecedeCreation() {
        assertFailsWith<IllegalArgumentException> {
            Notification(id = "notification-1", title = "Update", message = "Message", createdAt = 10, readAt = 9)
        }
    }

    @Test
    fun allModelsRejectInvalidIdentifiersAndTextLengths() {
        listOf<() -> Any>(
            { Task(id = " ", title = "Task", createdAt = 0, updatedAt = 0) },
            { Task(id = "task", title = "t".repeat(201), createdAt = 0, updatedAt = 0) },
            { Task(id = "task", title = "Task", description = "d".repeat(5001), createdAt = 0, updatedAt = 0) },
            { Task(id = "task", title = "Task", category = "c".repeat(121), createdAt = 0, updatedAt = 0) },
            { Idea(id = " ", title = "Idea", createdAt = 0, updatedAt = 0) },
            { Idea(id = "idea", title = "i".repeat(201), createdAt = 0, updatedAt = 0) },
            { Idea(id = "idea", title = "Idea", description = "d".repeat(10001), createdAt = 0, updatedAt = 0) },
            { Idea(id = "idea", title = "Idea", category = "c".repeat(121), createdAt = 0, updatedAt = 0) },
            { Company(id = " ", name = "Company", createdAt = 0, updatedAt = 0) },
            { Company(id = "company", name = "c".repeat(201), createdAt = 0, updatedAt = 0) },
            { Company(id = "company", name = "Company", website = "w".repeat(2049), createdAt = 0, updatedAt = 0) },
            { Company(id = "company", name = "Company", industry = "i".repeat(121), createdAt = 0, updatedAt = 0) },
            { Company(id = "company", name = "Company", notes = "n".repeat(5001), createdAt = 0, updatedAt = 0) },
            { Job(id = " ", title = "Job", createdAt = 0, updatedAt = 0) },
            { Job(id = "job", title = "j".repeat(201), createdAt = 0, updatedAt = 0) },
            { Job(id = "job", title = "Job", companyId = " ", createdAt = 0, updatedAt = 0) },
            { Job(id = "job", title = "Job", description = "d".repeat(10001), createdAt = 0, updatedAt = 0) },
            { Job(id = "job", title = "Job", location = "l".repeat(201), createdAt = 0, updatedAt = 0) },
            { Job(id = "job", title = "Job", postingUrl = "u".repeat(2049), createdAt = 0, updatedAt = 0) },
            { TimeEntry(id = " ", taskId = "task", startedAt = 0, createdAt = 0) },
            { TimeEntry(id = "entry", taskId = " ", startedAt = 0, createdAt = 0) },
            { TimeEntry(id = "entry", taskId = "task", startedAt = 0, note = "n".repeat(2001), createdAt = 0) },
            { Notification(id = " ", title = "Notice", message = "Message", createdAt = 0) },
            { Notification(id = "notice", title = " ", message = "Message", createdAt = 0) },
            { Notification(id = "notice", title = "t".repeat(201), message = "Message", createdAt = 0) },
            { Notification(id = "notice", title = "Notice", message = " ", createdAt = 0) },
            { Notification(id = "notice", title = "Notice", message = "m".repeat(5001), createdAt = 0) },
            { AppSetting(key = "k".repeat(101), value = "value", updatedAt = 0) },
            { AppSetting(key = "key", value = "v".repeat(5001), updatedAt = 0) },
        ).forEach(::assertInvalid)
    }

    @Test
    fun allModelsRejectInvalidTimestampsAndReferences() {
        listOf<() -> Any>(
            { Task(id = "task", title = "Task", companyId = " ", createdAt = 0, updatedAt = 0) },
            { Task(id = "task", title = "Task", dueAt = -1, createdAt = 0, updatedAt = 0) },
            { Task(id = "task", title = "Task", createdAt = -1, updatedAt = 0) },
            { Task(id = "task", title = "Task", createdAt = 1, updatedAt = 0) },
            { Idea(id = "idea", title = "Idea", createdAt = -1, updatedAt = 0) },
            { Idea(id = "idea", title = "Idea", createdAt = 1, updatedAt = 0) },
            { Company(id = "company", name = "Company", createdAt = -1, updatedAt = 0) },
            { Company(id = "company", name = "Company", createdAt = 1, updatedAt = 0) },
            { Job(id = "job", title = "Job", appliedAt = -1, createdAt = 0, updatedAt = 0) },
            { Job(id = "job", title = "Job", followUpAt = -1, createdAt = 0, updatedAt = 0) },
            { Job(id = "job", title = "Job", createdAt = -1, updatedAt = 0) },
            { Job(id = "job", title = "Job", createdAt = 1, updatedAt = 0) },
            { TimeEntry(id = "entry", taskId = "task", startedAt = -1, createdAt = 0) },
            { TimeEntry(id = "entry", taskId = "task", startedAt = 2, endedAt = 1, createdAt = 0) },
            { TimeEntry(id = "entry", taskId = "task", startedAt = 0, createdAt = -1) },
            { Notification(id = "notice", title = "Notice", message = "Message", createdAt = -1) },
            { Notification(id = "notice", title = "Notice", message = "Message", createdAt = 1, readAt = 0) },
            { AppSetting(key = "key", value = "value", updatedAt = -1) },
        ).forEach(::assertInvalid)
    }

    @Test
    fun modelTextAndTimestampBoundariesAreInclusive() {
        assertEquals(
            200,
            Task(
                "task",
                "t".repeat(200),
                "d".repeat(5000),
                category = "c".repeat(120),
                dueAt = 0,
                createdAt = 0,
                updatedAt = 0,
            ).title.length,
        )
        assertEquals(
            10000,
            Idea("idea", "Idea", "d".repeat(10000), category = "c".repeat(120), createdAt = 0, updatedAt = 0)
                .description?.length,
        )
        assertEquals(
            200,
            Company("company", "c".repeat(200), "w".repeat(2048), "i".repeat(120), "n".repeat(5000), 0, 0)
                .name.length,
        )
        assertEquals(
            200,
            Job(
                "job",
                "j".repeat(200),
                description = "d".repeat(10000),
                location = "l".repeat(200),
                postingUrl = "u".repeat(2048),
                appliedAt = 0,
                followUpAt = 0,
                createdAt = 0,
                updatedAt = 0,
            ).title.length,
        )
        assertEquals(
            2000,
            TimeEntry("entry", "task", 0, endedAt = 0, note = "n".repeat(2000), createdAt = 0).note?.length,
        )
        assertEquals(5000, Notification("notice", "t".repeat(200), "m".repeat(5000), 0, readAt = 0).message.length)
        assertEquals(5000, AppSetting("k".repeat(100), "v".repeat(5000), 0).value.length)
    }

    @Test
    fun applicationDataSummaryTotalsEveryEntityCount() {
        val summary = ApplicationDataSummary(
            companies = 1,
            tasks = 2,
            ideas = 3,
            jobs = 4,
            timeEntries = 5,
            notifications = 6,
        )

        assertEquals(21L, summary.total)
    }

    private fun assertInvalid(block: () -> Any) {
        assertFailsWith<IllegalArgumentException> { block() }
    }
}