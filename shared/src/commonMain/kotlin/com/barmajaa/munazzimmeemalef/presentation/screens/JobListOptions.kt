package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.presentation.calendar.parseHijriDate

internal enum class JobSortOrder(val label: String) {
    RecentlyUpdated("الأحدث تعديلًا"),
    RecentlyCreated("الأحدث إضافةً"),
    FollowUpDate("موعد المتابعة"),
    Title("المسمى الوظيفي"),
}

internal fun filterAndSortJobs(
    jobs: List<Job>,
    companyNames: Map<String, String>,
    query: String,
    status: JobStatus?,
    companyId: String?,
    sortOrder: JobSortOrder,
): List<Job> {
    val normalizedQuery = query.trim().lowercase()
    val matchingJobs = jobs.asSequence()
        .filter { job ->
            normalizedQuery.isBlank() || listOfNotNull(
                job.title,
                job.description,
                job.location,
                job.postingUrl,
                job.companyId?.let(companyNames::get),
            ).any { it.lowercase().contains(normalizedQuery) }
        }
        .filter { status == null || it.status == status }
        .filter { companyId == null || it.companyId == companyId }
        .toList()

    return when (sortOrder) {
        JobSortOrder.RecentlyUpdated -> matchingJobs.sortedWith(
            compareByDescending<Job> { it.updatedAt }.thenByDescending { it.createdAt },
        )

        JobSortOrder.RecentlyCreated -> matchingJobs.sortedWith(
            compareByDescending<Job> { it.createdAt }.thenByDescending { it.updatedAt },
        )

        JobSortOrder.FollowUpDate -> matchingJobs.sortedWith(
            compareBy<Job> { it.followUpAt ?: Long.MAX_VALUE }.thenBy { it.title.lowercase() },
        )

        JobSortOrder.Title -> matchingJobs.sortedBy { it.title.lowercase() }
    }
}

internal fun JobStatus.label(): String = when (this) {
    JobStatus.SAVED -> "محفوظة"
    JobStatus.APPLIED -> "تم التقديم"
    JobStatus.INTERVIEWING -> "مقابلة"
    JobStatus.OFFER -> "عرض وظيفي"
    JobStatus.REJECTED -> "مرفوضة"
    JobStatus.WITHDRAWN -> "منسحبة"
}

internal fun parseJobDate(value: String): Long? = parseHijriDate(value)