package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JobListOptionsTest {
    private val jobs = listOf(
        Job(
            id = "job-1",
            title = "Product designer",
            companyId = "company-1",
            description = "Design accessible tools",
            status = JobStatus.INTERVIEWING,
            location = "Remote",
            followUpAt = 300,
            createdAt = 10,
            updatedAt = 40,
        ),
        Job(
            id = "job-2",
            title = "Software engineer",
            companyId = "company-2",
            status = JobStatus.APPLIED,
            location = "Riyadh",
            appliedAt = 200,
            followUpAt = 100,
            createdAt = 20,
            updatedAt = 30,
        ),
        Job(
            id = "job-3",
            title = "UX researcher",
            status = JobStatus.SAVED,
            location = "Remote",
            createdAt = 30,
            updatedAt = 35,
        ),
    )
    private val companyNames = mapOf("company-1" to "Acme", "company-2" to "Barmajaa")

    @Test
    fun searchMatchesCompanyAndLocationAndCombinesStatusAndCompanyFilters() {
        val result = filterAndSortJobs(
            jobs = jobs,
            companyNames = companyNames,
            query = "ACME",
            status = JobStatus.INTERVIEWING,
            companyId = "company-1",
            sortOrder = JobSortOrder.Title,
        )

        assertEquals(listOf("job-1"), result.map { it.id })
    }

    @Test
    fun followUpSortPlacesJobsWithoutFollowUpDateLast() {
        val result = filterAndSortJobs(
            jobs = jobs,
            companyNames = companyNames,
            query = "",
            status = null,
            companyId = null,
            sortOrder = JobSortOrder.FollowUpDate,
        )

        assertEquals(listOf("job-2", "job-1", "job-3"), result.map { it.id })
    }

    @Test
    fun isoDatesParseAndRejectInvalidCalendarDates() {
        assertEquals(0L, parseJobDate("1970-01-01"))
        assertEquals(951_782_400_000L, parseJobDate("2000-02-29"))
        assertNull(parseJobDate("1900-02-29"))
        assertNull(parseJobDate("2025-02-30"))
        assertNull(parseJobDate("2025-2-03"))
    }
}