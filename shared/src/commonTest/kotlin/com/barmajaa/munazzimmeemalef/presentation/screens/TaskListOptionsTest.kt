package com.barmajaa.munazzimmeemalef.presentation.screens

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
    fun taskDatesFormatAsIsoCalendarDates() {
        assertEquals("1970-01-01", formatTaskDate(0))
        assertEquals("2000-02-29", formatTaskDate(951_782_400_000))
    }
}