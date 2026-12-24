package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus

internal enum class IdeaSortOrder(val label: String) {
    RecentlyUpdated("الأحدث تعديلًا"),
    RecentlyCreated("الأحدث إضافةً"),
    Title("العنوان"),
}

internal fun filterAndSortIdeas(
    ideas: List<Idea>,
    query: String,
    status: IdeaStatus?,
    category: String?,
    sortOrder: IdeaSortOrder,
): List<Idea> {
    val normalizedQuery = query.trim().lowercase()
    val matchingIdeas = ideas.asSequence()
        .filter { idea ->
            normalizedQuery.isBlank() || listOfNotNull(idea.title, idea.description, idea.category)
                .any { it.lowercase().contains(normalizedQuery) }
        }
        .filter { status == null || it.status == status }
        .filter { category == null || it.category.equals(category, ignoreCase = true) }
        .toList()

    return when (sortOrder) {
        IdeaSortOrder.RecentlyUpdated -> matchingIdeas.sortedWith(
            compareByDescending<Idea> { it.updatedAt }.thenByDescending { it.createdAt },
        )

        IdeaSortOrder.RecentlyCreated -> matchingIdeas.sortedWith(
            compareByDescending<Idea> { it.createdAt }.thenByDescending { it.updatedAt },
        )

        IdeaSortOrder.Title -> matchingIdeas.sortedBy { it.title.lowercase() }
    }
}

internal fun IdeaStatus.label(): String = when (this) {
    IdeaStatus.CAPTURED -> "مسجلة"
    IdeaStatus.EXPLORING -> "قيد الاستكشاف"
    IdeaStatus.ACTIONABLE -> "قابلة للتنفيذ"
    IdeaStatus.ARCHIVED -> "مؤرشفة"
}