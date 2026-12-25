package com.barmajaa.munazzimmeemalef.domain.model

import kotlin.test.Test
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
}