package com.barmajaa.munazzimmeemalef.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SearchCriteriaValidationTest {
    @Test
    fun taskCriteriaRequireValidFiltersAndOrderedDateBounds() {
        listOf<() -> Any>(
            { TaskSearchCriteria(category = " ") },
            { TaskSearchCriteria(companyId = " ") },
            { TaskSearchCriteria(dueAtOrAfter = -1) },
            { TaskSearchCriteria(dueAtOrBefore = -1) },
            { TaskSearchCriteria(dueAtOrAfter = 11, dueAtOrBefore = 10) },
        ).forEach(::assertInvalid)

        assertEquals(0L, TaskSearchCriteria(dueAtOrAfter = 0, dueAtOrBefore = 0).dueAtOrAfter)
    }

    @Test
    fun ideaJobAndCompanyCriteriaRejectBlankFilters() {
        listOf<() -> Any>(
            { IdeaSearchCriteria(category = " ") },
            { JobSearchCriteria(companyId = " ") },
            { CompanySearchCriteria(industry = " ") },
        ).forEach(::assertInvalid)

        assertEquals("Design", IdeaSearchCriteria(category = "Design").category)
        assertEquals("company-1", JobSearchCriteria(companyId = "company-1").companyId)
        assertEquals("Technology", CompanySearchCriteria(industry = "Technology").industry)
    }

    private fun assertInvalid(block: () -> Any) {
        assertFailsWith<IllegalArgumentException> { block() }
    }
}