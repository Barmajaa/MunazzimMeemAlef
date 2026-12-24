package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import kotlin.test.Test
import kotlin.test.assertEquals

class GlobalSearchOptionsTest {
    private val results = listOf(
        GlobalSearchResult(
            id = "task-1",
            type = SearchResultType.Task,
            title = "Prepare proposal",
            subtitle = "High priority",
            searchableText = "Prepare proposal client high priority",
            route = AppRoute.Tasks,
            updatedAt = 3,
        ),
        GlobalSearchResult(
            id = "idea-1",
            type = SearchResultType.Idea,
            title = "Reading club",
            subtitle = "Community",
            searchableText = "Reading club community monthly books",
            route = AppRoute.Ideas,
            updatedAt = 2,
        ),
        GlobalSearchResult(
            id = "job-1",
            type = SearchResultType.Job,
            title = "Product designer",
            subtitle = "Acme",
            searchableText = "Product designer Acme remote",
            route = AppRoute.Jobs,
            updatedAt = 1,
        ),
    )

    @Test
    fun searchIsCaseInsensitiveAndMatchesAllTermsAcrossTheIndexedText() {
        val filtered = filterGlobalSearchResults(results, "CLIENT PROPOSAL", SearchResultType.All)

        assertEquals(listOf("task-1"), filtered.map { it.id })
    }

    @Test
    fun typeFilterCombinesWithTheSearchQuery() {
        val filtered = filterGlobalSearchResults(results, "remote", SearchResultType.Job)

        assertEquals(listOf("job-1"), filtered.map { it.id })
        assertEquals(emptyList(), filterGlobalSearchResults(results, "remote", SearchResultType.Task))
    }

    @Test
    fun blankQueryLeavesAllResultsVisibleForTheSelectedType() {
        assertEquals(results, filterGlobalSearchResults(results, "   ", SearchResultType.All))
        assertEquals(listOf("idea-1"), filterGlobalSearchResults(results, "", SearchResultType.Idea).map { it.id })
    }
}