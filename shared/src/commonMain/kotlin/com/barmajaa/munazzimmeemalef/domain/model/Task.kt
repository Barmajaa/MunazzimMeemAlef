package com.barmajaa.munazzimmeemalef.domain.model

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE,
    CANCELLED,
}

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT,
}

data class Task(
    val id: String,
    val title: String,
    val description: String? = null,
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: String? = null,
    val companyId: String? = null,
    val taskProjectId: String? = null,
    val dueAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
) {
    init {
        require(id.isNotBlank())
        require(title.isNotBlank() && title.length <= 200)
        require(description == null || description.length <= 5000)
        require(category == null || category.length <= 120)
        require(companyId == null || companyId.isNotBlank())
        require(taskProjectId == null || taskProjectId.isNotBlank())
        require(dueAt == null || dueAt >= 0)
        require(createdAt >= 0 && updatedAt >= createdAt)
    }
}