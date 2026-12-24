package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class IdeaListOptionsTest {
    private val ideas = listOf(
        Idea(
            id = "idea-1",
            title = "Plan a community garden",
            description = "Find a local space for growing vegetables",
            status = IdeaStatus.EXPLORING,
            category = "Community",
            createdAt = 10,
            updatedAt = 30,
        ),
        Idea(
            id = "idea-2",
            title = "Learn pottery",
            status = IdeaStatus.CAPTURED,
            category = "Personal",
            createdAt = 20,
            updatedAt = 20,
        ),
        Idea(
            id = "idea-3",
            title = "Share garden produce",
            status = IdeaStatus.ACTIONABLE,
            category = "Community",
            createdAt = 30,
            updatedAt = 40,
        ),
    )

    @Test
    fun searchMatchesTitleDescriptionAndCategoryAndCombinesFilters() {
        val result = filterAndSortIdeas(
            ideas = ideas,
            query = "SPACE",
            status = IdeaStatus.EXPLORING,
            category = "community",
            sortOrder = IdeaSortOrder.Title,
        )

        assertEquals(listOf("idea-1"), result.map { it.id })
    }

    @Test
    fun recentlyUpdatedSortPlacesMostRecentlyUpdatedIdeaFirst() {
        val result = filterAndSortIdeas(
            ideas = ideas,
            query = "",
            status = null,
            category = null,
            sortOrder = IdeaSortOrder.RecentlyUpdated,
        )

        assertEquals(listOf("idea-3", "idea-1", "idea-2"), result.map { it.id })
    }

    @Test
    fun recentlyCreatedSortPlacesNewestIdeaFirst() {
        val result = filterAndSortIdeas(
            ideas = ideas,
            query = "",
            status = null,
            category = null,
            sortOrder = IdeaSortOrder.RecentlyCreated,
        )

        assertEquals(listOf("idea-3", "idea-2", "idea-1"), result.map { it.id })
    }

    @Test
    fun titleSortIsCaseInsensitive() {
        val result = filterAndSortIdeas(
            ideas = ideas,
            query = "",
            status = null,
            category = null,
            sortOrder = IdeaSortOrder.Title,
        )

        assertEquals(listOf("idea-2", "idea-1", "idea-3"), result.map { it.id })
    }
}