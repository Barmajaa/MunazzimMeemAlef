package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus

internal enum class TaskSortOrder(val label: String) {
    DueDate("موعد الاستحقاق"),
    Priority("الأولوية"),
    Title("العنوان"),
    RecentlyUpdated("الأحدث تعديلًا"),
}

internal fun filterAndSortTasks(
    tasks: List<Task>,
    query: String,
    status: TaskStatus?,
    priority: TaskPriority?,
    category: String?,
    sortOrder: TaskSortOrder,
): List<Task> {
    val normalizedQuery = query.trim().lowercase()
    val matchingTasks = tasks.asSequence()
        .filter { task ->
            normalizedQuery.isBlank() || listOfNotNull(task.title, task.description, task.category)
                .any { it.lowercase().contains(normalizedQuery) }
        }
        .filter { status == null || it.status == status }
        .filter { priority == null || it.priority == priority }
        .filter { category == null || it.category.equals(category, ignoreCase = true) }
        .toList()

    return when (sortOrder) {
        TaskSortOrder.DueDate -> matchingTasks.sortedWith(
            compareBy<Task> { it.dueAt ?: Long.MAX_VALUE }.thenBy { it.title.lowercase() },
        )

        TaskSortOrder.Priority -> matchingTasks.sortedWith(
            compareByDescending<Task> { it.priority.ordinal }.thenBy { it.title.lowercase() },
        )

        TaskSortOrder.Title -> matchingTasks.sortedBy { it.title.lowercase() }
        TaskSortOrder.RecentlyUpdated -> matchingTasks.sortedWith(
            compareByDescending<Task> { it.updatedAt }.thenByDescending { it.createdAt },
        )
    }
}

internal fun formatTaskDate(timestamp: Long): String {
    val daysSinceEpoch = timestamp / MILLIS_PER_DAY + DAYS_TO_UNIX_EPOCH
    val era = if (daysSinceEpoch >= 0) {
        daysSinceEpoch / DAYS_PER_ERA
    } else {
        (daysSinceEpoch - (DAYS_PER_ERA - 1)) / DAYS_PER_ERA
    }
    val dayOfEra = daysSinceEpoch - era * DAYS_PER_ERA
    val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36524 - dayOfEra / 146096) / 365
    var year = yearOfEra + era * 400
    val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
    val monthPrime = (5 * dayOfYear + 2) / 153
    val day = dayOfYear - (153 * monthPrime + 2) / 5 + 1
    val month = monthPrime + if (monthPrime < 10) 3 else -9
    year += if (month <= 2) 1 else 0

    val date = "${day.toString().padStart(2, '0')}/${month.toString().padStart(2, '0')}/${year.toString().padStart(4, '0')}"
    return date.map { digit ->
        when (digit) {
            '0' -> '٠'
            '1' -> '١'
            '2' -> '٢'
            '3' -> '٣'
            '4' -> '٤'
            '5' -> '٥'
            '6' -> '٦'
            '7' -> '٧'
            '8' -> '٨'
            '9' -> '٩'
            else -> digit
        }
    }.joinToString("")
}

private const val MILLIS_PER_DAY = 86_400_000L
private const val DAYS_TO_UNIX_EPOCH = 719_468L
private const val DAYS_PER_ERA = 146_097L