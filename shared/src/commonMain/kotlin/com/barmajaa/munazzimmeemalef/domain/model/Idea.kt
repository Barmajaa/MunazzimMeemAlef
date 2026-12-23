package com.barmajaa.munazzimmeemalef.domain.model

enum class IdeaStatus {
    CAPTURED,
    EXPLORING,
    ACTIONABLE,
    ARCHIVED,
}

data class Idea(
    val id: String,
    val title: String,
    val description: String? = null,
    val status: IdeaStatus = IdeaStatus.CAPTURED,
    val category: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
) {
    init {
        require(id.isNotBlank())
        require(title.isNotBlank() && title.length <= 200)
        require(description == null || description.length <= 10000)
        require(category == null || category.length <= 120)
        require(createdAt >= 0 && updatedAt >= createdAt)
    }
}