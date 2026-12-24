package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus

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

internal fun parseJobDate(value: String): Long? {
    val parts = value.trim().split('-')
    if (parts.size != 3 || parts[0].length != 4 || parts[1].length != 2 || parts[2].length != 2) return null

    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (year < 1970 || month !in 1..12) return null

    val leapYear = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    val daysInMonth = when (month) {
        2 -> if (leapYear) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
    if (day !in 1..daysInMonth) return null

    var adjustedYear = year
    if (month <= 2) adjustedYear -= 1
    val era = adjustedYear / 400
    val yearOfEra = adjustedYear - era * 400
    val monthPrime = month + if (month > 2) -3 else 9
    val dayOfYear = (153 * monthPrime + 2) / 5 + day - 1
    val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
    val daysSinceEpoch = era * 146_097 + dayOfEra - DAYS_TO_UNIX_EPOCH
    return daysSinceEpoch.toLong() * MILLIS_PER_DAY
}

private const val MILLIS_PER_DAY = 86_400_000L
private const val DAYS_TO_UNIX_EPOCH = 719_468