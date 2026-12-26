package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class TaskListOptionsTest {
    private val tasks = listOf(
        Task(
            id = "task-1",
            title = "Write proposal",
            description = "Draft for the client",
            status = TaskStatus.IN_PROGRESS,
            priority = TaskPriority.HIGH,
            category = "Work",
            dueAt = 200,
            createdAt = 1,
            updatedAt = 3,
        ),
        Task(
            id = "task-2",
            title = "Buy groceries",
            status = TaskStatus.TODO,
            priority = TaskPriority.LOW,
            dueAt = null,
            createdAt = 2,
            updatedAt = 2,
        ),
        Task(
            id = "task-3",
            title = "Review proposal",
            status = TaskStatus.DONE,
            priority = TaskPriority.URGENT,
            category = "Work",
            dueAt = 100,
            createdAt = 3,
            updatedAt = 4,
        ),
    )

    @Test
    fun searchMatchesTitleDescriptionAndCategoryAndCombinesFilters() {
        val result = filterAndSortTasks(
            tasks = tasks,
            query = "CLIENT",
            status = TaskStatus.IN_PROGRESS,
            priority = TaskPriority.HIGH,
            category = "work",
            sortOrder = TaskSortOrder.Title,
        )

        assertEquals(listOf("task-1"), result.map { it.id })
    }

    @Test
    fun dueDateSortPlacesTasksWithoutDueDateLast() {
        val result = filterAndSortTasks(
            tasks = tasks,
            query = "",
            status = null,
            priority = null,
            category = null,
            sortOrder = TaskSortOrder.DueDate,
        )

        assertEquals(listOf("task-3", "task-1", "task-2"), result.map { it.id })
    }

    @Test
    fun prioritySortPlacesUrgentTasksFirst() {
        val result = filterAndSortTasks(
            tasks = tasks,
            query = "",
            status = null,
            priority = null,
            category = null,
            sortOrder = TaskSortOrder.Priority,
        )

        assertEquals(listOf("task-3", "task-1", "task-2"), result.map { it.id })
    }

    @Test
    fun taskDatesFormatAsHijriCalendarDates() {
        assertEquals("\u2066٢٢-١٠-١٣٨٩ هـ\u2069", formatTaskDate(0))
    }

    @Test
    fun taskDropPositionResolvesToContainingStatusColumn() {
        val dropTargets = mapOf(
            TaskStatus.TODO to Rect(0f, 0f, 100f, 200f),
            TaskStatus.IN_PROGRESS to Rect(110f, 0f, 210f, 200f),
        )

        assertEquals(TaskStatus.IN_PROGRESS, taskStatusAt(Offset(150f, 100f), dropTargets))
        assertEquals(null, taskStatusAt(Offset(105f, 100f), dropTargets))
    }
}