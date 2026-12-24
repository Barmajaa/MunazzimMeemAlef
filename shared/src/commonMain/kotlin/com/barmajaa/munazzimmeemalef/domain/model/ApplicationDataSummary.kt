package com.barmajaa.munazzimmeemalef.domain.model

data class ApplicationDataSummary(
    val companies: Long,
    val tasks: Long,
    val ideas: Long,
    val jobs: Long,
    val timeEntries: Long,
    val notifications: Long,
) {
    val total: Long
        get() = companies + tasks + ideas + jobs + timeEntries + notifications
}