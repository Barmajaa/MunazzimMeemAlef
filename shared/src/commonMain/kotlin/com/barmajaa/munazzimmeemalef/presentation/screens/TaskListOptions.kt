package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.presentation.calendar.formatHijriDate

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

internal fun formatTaskDate(timestamp: Long): String = formatHijriDate(timestamp)

internal fun taskStatusAt(position: Offset, dropTargets: Map<TaskStatus, Rect>): TaskStatus? =
    dropTargets.entries.firstOrNull { (_, bounds) -> bounds.contains(position) }?.key