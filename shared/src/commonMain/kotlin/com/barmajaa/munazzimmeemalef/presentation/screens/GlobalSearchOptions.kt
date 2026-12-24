package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute

internal enum class SearchResultType(val label: String) {
    All("الكل"),
    Task("المهام"),
    Idea("الأفكار"),
    Job("الفرص المهنية"),
    Company("الشركات"),
}

internal data class GlobalSearchResult(
    val id: String,
    val type: SearchResultType,
    val title: String,
    val subtitle: String,
    val searchableText: String,
    val route: AppRoute,
    val updatedAt: Long,
)

internal fun filterGlobalSearchResults(
    results: List<GlobalSearchResult>,
    query: String,
    type: SearchResultType,
): List<GlobalSearchResult> {
    val queryTerms = query.trim().split(Regex("\\s+")).filter(String::isNotBlank)
    return results.filter { result ->
        (type == SearchResultType.All || result.type == type) &&
            queryTerms.all { term -> result.searchableText.contains(term, ignoreCase = true) }
    }
}