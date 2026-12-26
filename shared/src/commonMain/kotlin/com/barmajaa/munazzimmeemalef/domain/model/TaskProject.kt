package com.barmajaa.munazzimmeemalef.domain.model

data class TaskProject(
    val id: String,
    val name: String,
    val companyId: String? = null,
    val ideaId: String? = null,
    val methodology: TaskManagementMethodology = TaskManagementMethodology.KANBAN,
    val createdAt: Long,
    val updatedAt: Long,
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank() && name.length <= 200)
        require(companyId == null || companyId.isNotBlank())
        require(ideaId == null || ideaId.isNotBlank())
        require(createdAt >= 0 && updatedAt >= createdAt)
    }
}