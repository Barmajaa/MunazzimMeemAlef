package com.barmajaa.munazzimmeemalef.domain.model

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val createdAt: Long,
    val readAt: Long? = null,
) {
    init {
        require(id.isNotBlank())
        require(title.isNotBlank() && title.length <= 200)
        require(message.isNotBlank() && message.length <= 5000)
        require(createdAt >= 0)
        require(readAt == null || readAt >= createdAt)
    }
}