package com.barmajaa.munazzimmeemalef.domain.model

data class TimeEntry(
    val id: String,
    val taskId: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val note: String? = null,
    val createdAt: Long,
) {
    init {
        require(id.isNotBlank())
        require(taskId.isNotBlank())
        require(startedAt >= 0)
        require(endedAt == null || endedAt >= startedAt)
        require(note == null || note.length <= 2000)
        require(createdAt >= 0)
    }
}