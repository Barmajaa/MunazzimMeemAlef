package com.barmajaa.munazzimmeemalef.domain.model

data class AppSetting(
    val key: String,
    val value: String,
    val updatedAt: Long,
) {
    init {
        require(key.isNotBlank() && key.length <= 100)
        require(value.length <= 5000)
        require(updatedAt >= 0)
    }
}