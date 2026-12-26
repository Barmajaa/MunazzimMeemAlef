package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus

internal data class TaskBoardColumn(
    val id: String,
    val arabicLabel: String,
    val englishLabel: String,
    val contains: (Task) -> Boolean,
    val moveTaskHere: (Task) -> Task,
)

internal fun taskBoardColumns(
    methodology: TaskManagementMethodology,
    now: Long,
): List<TaskBoardColumn> = when (methodology) {
    TaskManagementMethodology.KANBAN -> statusColumns(
        listOf("لم تبدأ", "قيد التنفيذ", "مكتملة", "ملغاة"),
        listOf("To do", "In progress", "Done", "Cancelled"),
    )
    TaskManagementMethodology.SCRUM -> statusColumns(
        listOf("قائمة الأعمال", "السبرنت الحالي", "مكتملة", "مستبعدة"),
        listOf("Product backlog", "Current sprint", "Done", "Removed"),
    )
    TaskManagementMethodology.TIMEBOXING -> timeboxingColumns(now)
    TaskManagementMethodology.GTD -> statusColumns(
        listOf("الوارد", "الإجراء التالي", "منجزة", "لاحقًا"),
        listOf("Inbox", "Next action", "Done", "Someday"),
    )
    TaskManagementMethodology.MOSCOW -> priorityColumns()
    TaskManagementMethodology.EISENHOWER_MATRIX -> eisenhowerColumns(now)
}

private fun statusColumns(arabicLabels: List<String>, englishLabels: List<String>): List<TaskBoardColumn> =
    TaskStatus.entries.mapIndexed { index, status ->
        TaskBoardColumn(
            id = status.name,
            arabicLabel = arabicLabels[index],
            englishLabel = englishLabels[index],
            contains = { it.status == status },
            moveTaskHere = { it.copy(status = status) },
        )
    }

private fun priorityColumns(): List<TaskBoardColumn> = listOf(
    TaskPriority.URGENT to ("ضرورية" to "Must have"),
    TaskPriority.HIGH to ("مهمة" to "Should have"),
    TaskPriority.MEDIUM to ("اختيارية" to "Could have"),
    TaskPriority.LOW to ("مستبعدة" to "Won't have"),
).map { (priority, labels) ->
    TaskBoardColumn(
        id = priority.name,
        arabicLabel = labels.first,
        englishLabel = labels.second,
        contains = { it.priority == priority },
        moveTaskHere = { it.copy(priority = priority) },
    )
}

private fun timeboxingColumns(now: Long): List<TaskBoardColumn> {
    val todayLimit = now + DAY_IN_MILLIS
    val weekLimit = now + 7 * DAY_IN_MILLIS
    val isActive = { task: Task -> task.status != TaskStatus.DONE && task.status != TaskStatus.CANCELLED }
    return listOf(
        TaskBoardColumn(
            id = "today",
            arabicLabel = "اليوم أو متأخرة",
            englishLabel = "Today or overdue",
            contains = { task -> isActive(task) && task.dueAt != null && task.dueAt <= todayLimit },
            moveTaskHere = { task ->
                task.copy(status = if (isActive(task)) task.status else TaskStatus.TODO, dueAt = now)
            },
        ),
        TaskBoardColumn(
            id = "this_week",
            arabicLabel = "هذا الأسبوع",
            englishLabel = "This week",
            contains = { task ->
                isActive(task) && task.dueAt != null && task.dueAt > todayLimit && task.dueAt <= weekLimit
            },
            moveTaskHere = { task ->
                task.copy(
                    status = if (isActive(task)) task.status else TaskStatus.TODO,
                    dueAt = now + 3 * DAY_IN_MILLIS,
                )
            },
        ),
        TaskBoardColumn(
            id = "later",
            arabicLabel = "لاحقًا",
            englishLabel = "Later",
            contains = { task -> isActive(task) && (task.dueAt == null || task.dueAt > weekLimit) },
            moveTaskHere = { task ->
                task.copy(
                    status = if (isActive(task)) task.status else TaskStatus.TODO,
                    dueAt = now + 8 * DAY_IN_MILLIS,
                )
            },
        ),
        TaskBoardColumn(
            id = "completed",
            arabicLabel = "مكتملة",
            englishLabel = "Completed",
            contains = { it.status == TaskStatus.DONE || it.status == TaskStatus.CANCELLED },
            moveTaskHere = { it.copy(status = TaskStatus.DONE) },
        ),
    )
}

private fun eisenhowerColumns(now: Long): List<TaskBoardColumn> {
    val urgencyLimit = now + DAY_IN_MILLIS
    val quadrants = listOf(
        EisenhowerQuadrant("urgent_important", "عاجل ومهم", "Do first", TaskPriority.URGENT, true, true),
        EisenhowerQuadrant("important", "مهم وغير عاجل", "Schedule", TaskPriority.HIGH, false, true),
        EisenhowerQuadrant("urgent", "عاجل وغير مهم", "Delegate", TaskPriority.MEDIUM, true, false),
        EisenhowerQuadrant("neither", "غير عاجل وغير مهم", "Eliminate", TaskPriority.LOW, false, false),
    )
    return quadrants.map { quadrant ->
        TaskBoardColumn(
            id = quadrant.id,
            arabicLabel = quadrant.arabicLabel,
            englishLabel = quadrant.englishLabel,
            contains = { task ->
                val important = task.priority == TaskPriority.HIGH || task.priority == TaskPriority.URGENT
                val urgent = task.dueAt != null && task.dueAt <= urgencyLimit
                important == quadrant.important && urgent == quadrant.urgent
            },
            moveTaskHere = { task ->
                val currentlyUrgent = task.dueAt != null && task.dueAt <= urgencyLimit
                val dueAt = when {
                    quadrant.urgent && !currentlyUrgent -> urgencyLimit
                    !quadrant.urgent && currentlyUrgent -> null
                    else -> task.dueAt
                }
                task.copy(priority = quadrant.priority, dueAt = dueAt)
            },
        )
    }
}

private data class EisenhowerQuadrant(
    val id: String,
    val arabicLabel: String,
    val englishLabel: String,
    val priority: TaskPriority,
    val urgent: Boolean,
    val important: Boolean,
)

private const val DAY_IN_MILLIS = 86_400_000L