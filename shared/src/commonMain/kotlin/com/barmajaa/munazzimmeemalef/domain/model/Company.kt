package com.barmajaa.munazzimmeemalef.domain.model

data class Company(
    val id: String,
    val name: String,
    val website: String? = null,
    val industry: String? = null,
    val notes: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank() && name.length <= 200)
        require(website == null || website.length <= 2048)
        require(industry == null || industry.length <= 120)
        require(notes == null || notes.length <= 5000)
        require(createdAt >= 0 && updatedAt >= createdAt)
    }
}