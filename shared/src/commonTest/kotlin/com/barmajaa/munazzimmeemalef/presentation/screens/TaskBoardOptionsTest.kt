package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TaskBoardOptionsTest {
    @Test
    fun moscowColumnsGroupAndMoveTasksByPriority() {
        val columns = taskBoardColumns(TaskManagementMethodology.MOSCOW, now = 1_000_000)
        val task = sampleTask(priority = TaskPriority.HIGH)

        assertTrue(columns.single { it.id == TaskPriority.HIGH.name }.contains(task))
        val movedTask = columns.single { it.id == TaskPriority.URGENT.name }.moveTaskHere(task)
        assertEquals(TaskPriority.URGENT, movedTask.priority)
        assertEquals(TaskStatus.TODO, movedTask.status)
    }

    @Test
    fun eisenhowerColumnsSetImportanceAndUrgencyWhenTaskIsMoved() {
        val now = 1_000_000L
        val columns = taskBoardColumns(TaskManagementMethodology.EISENHOWER_MATRIX, now)
        val task = sampleTask(priority = TaskPriority.LOW)

        val movedTask = columns.single { it.id == "urgent_important" }.moveTaskHere(task)

        assertEquals(TaskPriority.URGENT, movedTask.priority)
        assertEquals(now + DAY_IN_MILLIS, movedTask.dueAt)
        assertTrue(columns.single { it.id == "urgent_important" }.contains(movedTask))
    }

    @Test
    fun scrumColumnsUseScrumLanguageAndMoveTaskStatus() {
        val columns = taskBoardColumns(TaskManagementMethodology.SCRUM, now = 1_000_000)

        assertEquals("Product backlog", columns.first().englishLabel)
        assertEquals(TaskStatus.IN_PROGRESS, columns[1].moveTaskHere(sampleTask()).status)
    }

    @Test
    fun timeboxingColumnsGroupByDueWindowAndRescheduleMovedTasks() {
        val now = 1_000_000L
        val columns = taskBoardColumns(TaskManagementMethodology.TIMEBOXING, now)
        val task = sampleTask()

        assertTrue(columns.single { it.id == "later" }.contains(task))
        val scheduledTask = columns.single { it.id == "this_week" }.moveTaskHere(task)
        assertEquals(now + 3 * DAY_IN_MILLIS, scheduledTask.dueAt)
        assertTrue(columns.single { it.id == "this_week" }.contains(scheduledTask))
        assertEquals(TaskStatus.DONE, columns.single { it.id == "completed" }.moveTaskHere(task).status)
    }

    private fun sampleTask(priority: TaskPriority = TaskPriority.MEDIUM) = Task(
        id = "task-1",
        title = "Plan release",
        priority = priority,
        createdAt = 0,
        updatedAt = 0,
    )

    private companion object {
        const val DAY_IN_MILLIS = 86_400_000L
    }
}