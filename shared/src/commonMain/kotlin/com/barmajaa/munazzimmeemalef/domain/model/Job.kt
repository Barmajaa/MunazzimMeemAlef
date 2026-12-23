package com.barmajaa.munazzimmeemalef.domain.model

enum class JobStatus {
    SAVED,
    APPLIED,
    INTERVIEWING,
    OFFER,
    REJECTED,
    WITHDRAWN,
}

data class Job(
    val id: String,
    val title: String,
    val companyId: String? = null,
    val description: String? = null,
    val status: JobStatus = JobStatus.SAVED,
    val location: String? = null,
    val postingUrl: String? = null,
    val appliedAt: Long? = null,
    val followUpAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
) {
    init {
        require(id.isNotBlank())
        require(title.isNotBlank() && title.length <= 200)
        require(companyId == null || companyId.isNotBlank())
        require(description == null || description.length <= 10000)
        require(location == null || location.length <= 200)
        require(postingUrl == null || postingUrl.length <= 2048)
        require(appliedAt == null || appliedAt >= 0)
        require(followUpAt == null || followUpAt >= 0)
        require(createdAt >= 0 && updatedAt >= createdAt)
    }
}