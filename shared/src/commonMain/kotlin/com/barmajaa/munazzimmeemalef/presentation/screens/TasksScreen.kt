package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.presentation.components.AppButton
import com.barmajaa.munazzimmeemalef.presentation.components.AppButtonVariant
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.AppConfirmationDialog
import com.barmajaa.munazzimmeemalef.presentation.components.AppDropdownMenu
import com.barmajaa.munazzimmeemalef.presentation.components.AppErrorState
import com.barmajaa.munazzimmeemalef.presentation.components.AppIconButton
import com.barmajaa.munazzimmeemalef.presentation.components.AppLoadingState
import com.barmajaa.munazzimmeemalef.presentation.components.AppSearchBar
import com.barmajaa.munazzimmeemalef.presentation.components.AppTextField
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
internal fun TasksScreen(repository: TaskRepository) {
    var tasks by remember { mutableStateOf(emptyList<Task>()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<TaskStatus?>(null) }
    var selectedPriority by remember { mutableStateOf<TaskPriority?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf(TaskSortOrder.DueDate) }
    var selectedTaskId by remember { mutableStateOf<String?>(null) }
    var taskFormVisible by remember { mutableStateOf(false) }
    var taskBeingEdited by remember { mutableStateOf<Task?>(null) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }
    val scope = rememberCoroutineScope()

    fun refreshTasks() {
        scope.launch {
            isLoading = true
            loadError = null
            try {
                tasks = repository.getAll()
            } catch (exception: Exception) {
                loadError = exception.message ?: "Tasks could not be loaded."
            } finally {
                isLoading = false
            }
        }
    }

    fun saveTask(task: Task, onSuccess: () -> Unit = {}) {
        scope.launch {
            isSaving = true
            operationError = null
            try {
                repository.save(task)
                tasks = repository.getAll()
                onSuccess()
            } catch (exception: Exception) {
                operationError = exception.message ?: "The task could not be saved."
            } finally {
                isSaving = false
            }
        }
    }

    fun deleteTask(task: Task) {
        scope.launch {
            isSaving = true
            operationError = null
            try {
                repository.delete(task.id)
                tasks = repository.getAll()
                if (selectedTaskId == task.id) selectedTaskId = null
                taskToDelete = null
            } catch (exception: Exception) {
                operationError = exception.message ?: "The task could not be deleted."
            } finally {
                isSaving = false
            }
        }
    }

    LaunchedEffect(repository) {
        refreshTasks()
    }

    val categories = remember(tasks) {
        tasks.mapNotNull { it.category?.takeIf(String::isNotBlank) }
            .distinct()
            .sortedBy(String::lowercase)
    }
    val visibleTasks = remember(tasks, searchQuery, selectedStatus, selectedPriority, selectedCategory, sortOrder) {
        filterAndSortTasks(
            tasks = tasks,
            query = searchQuery,
            status = selectedStatus,
            priority = selectedPriority,
            category = selectedCategory,
            sortOrder = sortOrder,
        )
    }
    val selectedTask = tasks.firstOrNull { it.id == selectedTaskId }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xl),
    ) {
        if (selectedTask == null) {
            TaskListHeader(onAddTask = {
                taskBeingEdited = null
                taskFormVisible = true
            })

            operationError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            if (isLoading) {
                AppLoadingState(message = "Loading tasks…")
            } else if (loadError != null && tasks.isEmpty()) {
                AppErrorState(
                    title = "Tasks are unavailable",
                    description = loadError.orEmpty(),
                    actionLabel = "Try again",
                    onAction = ::refreshTasks,
                )
            } else {
                AppSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "Search tasks, descriptions, or categories",
                )
                TaskFilterControls(
                    categories = categories,
                    selectedStatus = selectedStatus,
                    selectedPriority = selectedPriority,
                    selectedCategory = selectedCategory,
                    sortOrder = sortOrder,
                    onStatusSelected = { selectedStatus = it },
                    onPrioritySelected = { selectedPriority = it },
                    onCategorySelected = { selectedCategory = it },
                    onSortOrderSelected = { sortOrder = it },
                )

                if (loadError != null) {
                    Text(text = loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                }

                if (visibleTasks.isEmpty()) {
                    EmptyState(
                        icon = com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute.Tasks.icon,
                        title = if (tasks.isEmpty()) "No tasks yet" else "No matching tasks",
                        description = if (tasks.isEmpty()) {
                            "Add a task to plan your work and keep track of what matters."
                        } else {
                            "Try changing your search or filters to find a task."
                        },
                        actionLabel = if (tasks.isEmpty()) "Add a task" else null,
                        onAction = if (tasks.isEmpty()) {
                            {
                                taskBeingEdited = null
                                taskFormVisible = true
                            }
                        } else {
                            null
                        },
                    )
                } else {
                    Text(
                        text = "${visibleTasks.size} ${if (visibleTasks.size == 1) "task" else "tasks"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                        visibleTasks.forEach { task ->
                            TaskCard(
                                task = task,
                                enabled = !isSaving,
                                onOpen = { selectedTaskId = task.id },
                                onToggleComplete = { isComplete ->
                                    val status = if (isComplete) TaskStatus.DONE else TaskStatus.TODO
                                    saveTask(task.copy(status = status, updatedAt = maxOf(currentTimeMillis(), task.updatedAt)))
                                },
                                onEdit = {
                                    taskBeingEdited = task
                                    taskFormVisible = true
                                },
                                onDelete = { taskToDelete = task },
                            )
                        }
                    }
                }
            }
        } else {
            TaskDetailsScreen(
                task = selectedTask,
                onBack = { selectedTaskId = null },
                onEdit = {
                    taskBeingEdited = selectedTask
                    taskFormVisible = true
                },
                onDelete = { taskToDelete = selectedTask },
                onStatusSelected = { status ->
                    saveTask(
                        selectedTask.copy(status = status, updatedAt = maxOf(currentTimeMillis(), selectedTask.updatedAt)),
                    )
                },
            )
            operationError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    if (taskFormVisible) {
        TaskFormDialog(
            task = taskBeingEdited,
            categories = categories,
            saving = isSaving,
            onDismiss = {
                taskFormVisible = false
                taskBeingEdited = null
            },
            onSave = { title, description, status, priority, category, dueAt ->
                val now = currentTimeMillis()
                val existing = taskBeingEdited
                val task = Task(
                    id = existing?.id ?: "task-$now-${Random.nextInt()}",
                    title = title.trim(),
                    description = description.trim().takeIf(String::isNotEmpty),
                    status = status,
                    priority = priority,
                    category = category.trim().takeIf(String::isNotEmpty),
                    companyId = existing?.companyId,
                    dueAt = dueAt,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = maxOf(now, existing?.updatedAt ?: now),
                )
                saveTask(task) {
                    taskFormVisible = false
                    taskBeingEdited = null
                    if (existing != null) selectedTaskId = existing.id
                }
            },
        )
    }

    AppConfirmationDialog(
        visible = taskToDelete != null,
        title = "Delete task?",
        message = taskToDelete?.let { "\"${it.title}\" will be permanently deleted." }.orEmpty(),
        confirmText = "Delete",
        dismissText = "Keep task",
        destructive = true,
        onConfirm = { taskToDelete?.let(::deleteTask) },
        onDismissRequest = { taskToDelete = null },
    )
}

@Composable
private fun TaskListHeader(onAddTask: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            PageHeader(
                title = "Your tasks",
                description = "Plan, prioritize, and keep your work moving forward.",
            )
        }
        AppButton(text = "Add task", onClick = onAddTask, leadingIcon = Icons.Filled.Add)
    }
}

@Composable
private fun TaskFilterControls(
    categories: List<String>,
    selectedStatus: TaskStatus?,
    selectedPriority: TaskPriority?,
    selectedCategory: String?,
    sortOrder: TaskSortOrder,
    onStatusSelected: (TaskStatus?) -> Unit,
    onPrioritySelected: (TaskPriority?) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSortOrderSelected: (TaskSortOrder) -> Unit,
) {
    val statusOptions = listOf<TaskStatus?>(null) + TaskStatus.entries
    val priorityOptions = listOf<TaskPriority?>(null) + TaskPriority.entries
    val categoryOptions = listOf<String?>(null) + categories

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < AppDimensions.dashboardWideBreakpoint) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    TaskFilterDropdown(
                        items = statusOptions,
                        selectedItem = selectedStatus,
                        itemLabel = { it?.label() ?: ALL_STATUSES },
                        onItemSelected = onStatusSelected,
                        placeholder = ALL_STATUSES,
                        modifier = Modifier.weight(1f),
                    )
                    TaskFilterDropdown(
                        items = priorityOptions,
                        selectedItem = selectedPriority,
                        itemLabel = { it?.label() ?: ALL_PRIORITIES },
                        onItemSelected = onPrioritySelected,
                        placeholder = ALL_PRIORITIES,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    TaskFilterDropdown(
                        items = categoryOptions,
                        selectedItem = selectedCategory,
                        itemLabel = { it ?: ALL_CATEGORIES },
                        onItemSelected = onCategorySelected,
                        placeholder = ALL_CATEGORIES,
                        modifier = Modifier.weight(1f),
                    )
                    TaskFilterDropdown(
                        items = TaskSortOrder.entries,
                        selectedItem = sortOrder,
                        itemLabel = { it.label },
                        onItemSelected = onSortOrderSelected,
                        placeholder = "Sort tasks",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                TaskFilterDropdown(
                    items = statusOptions,
                    selectedItem = selectedStatus,
                    itemLabel = { it?.label() ?: ALL_STATUSES },
                    onItemSelected = onStatusSelected,
                    placeholder = ALL_STATUSES,
                    modifier = Modifier.weight(1f),
                )
                TaskFilterDropdown(
                    items = priorityOptions,
                    selectedItem = selectedPriority,
                    itemLabel = { it?.label() ?: ALL_PRIORITIES },
                    onItemSelected = onPrioritySelected,
                    placeholder = ALL_PRIORITIES,
                    modifier = Modifier.weight(1f),
                )
                TaskFilterDropdown(
                    items = categoryOptions,
                    selectedItem = selectedCategory,
                    itemLabel = { it ?: ALL_CATEGORIES },
                    onItemSelected = onCategorySelected,
                    placeholder = ALL_CATEGORIES,
                    modifier = Modifier.weight(1f),
                )
                TaskFilterDropdown(
                    items = TaskSortOrder.entries,
                    selectedItem = sortOrder,
                    itemLabel = { it.label },
                    onItemSelected = onSortOrderSelected,
                    placeholder = "Sort tasks",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun <T> TaskFilterDropdown(
    items: List<T>,
    selectedItem: T?,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    AppDropdownMenu(
        items = items,
        selectedItem = selectedItem,
        itemLabel = itemLabel,
        onItemSelected = onItemSelected,
        placeholder = placeholder,
        modifier = modifier,
    )
}

@Composable
private fun TaskCard(
    task: Task,
    enabled: Boolean,
    onOpen: () -> Unit,
    onToggleComplete: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val appColors = LocalAppColors.current
    Card(
        onClick = onOpen,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppDimensions.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, appColors.border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Checkbox(
                checked = task.status == TaskStatus.DONE,
                onCheckedChange = onToggleComplete,
                enabled = enabled,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(text = task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                task.description?.takeIf(String::isNotBlank)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    TaskBadge(text = task.status.label(), background = MaterialTheme.colorScheme.secondaryContainer)
                    TaskBadge(text = task.priority.label(), background = MaterialTheme.colorScheme.primaryContainer)
                    task.category?.let {
                        TaskBadge(text = it, background = MaterialTheme.colorScheme.surfaceVariant)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                task.dueAt?.let { dueAt ->
                    val overdue = dueAt / 86_400_000L < currentTimeMillis() / 86_400_000L && task.status != TaskStatus.DONE
                    Text(
                        text = "Due ${formatTaskDate(dueAt)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (overdue) appColors.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    AppIconButton(
                        icon = Icons.Filled.Edit,
                        contentDescription = "Edit ${task.title}",
                        onClick = onEdit,
                        enabled = enabled,
                    )
                    AppIconButton(
                        icon = Icons.Filled.Delete,
                        contentDescription = "Delete ${task.title}",
                        onClick = onDelete,
                        enabled = enabled,
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskBadge(text: String, background: androidx.compose.ui.graphics.Color) {
    Surface(color = background, shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun TaskDetailsScreen(
    task: Task,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStatusSelected: (TaskStatus) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        AppButton(
            text = "Back to tasks",
            onClick = onBack,
            leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
            variant = AppButtonVariant.Text,
        )
        PageHeader(title = task.title, description = "Task details and progress")
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.lg),
            ) {
                task.description?.takeIf(String::isNotBlank)?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyLarge)
                }
                TaskDetailRow(label = "Status") {
                    AppDropdownMenu(
                        items = TaskStatus.entries,
                        selectedItem = task.status,
                        itemLabel = { it.label() },
                        onItemSelected = onStatusSelected,
                    )
                }
                TaskDetailRow(label = "Priority") {
                    Text(text = task.priority.label(), style = MaterialTheme.typography.bodyLarge)
                }
                task.category?.let { category ->
                    TaskDetailRow(label = "Category") {
                        Text(text = category, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                TaskDetailRow(label = "Due date") {
                    Text(
                        text = task.dueAt?.let(::formatTaskDate) ?: "No due date",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                TaskDetailRow(label = "Created") {
                    Text(text = formatTaskDate(task.createdAt), style = MaterialTheme.typography.bodyLarge)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppButton(text = "Edit task", onClick = onEdit, leadingIcon = Icons.Filled.Edit)
                    AppButton(
                        text = "Delete task",
                        onClick = onDelete,
                        leadingIcon = Icons.Filled.Delete,
                        variant = AppButtonVariant.Outlined,
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskDetailRow(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskFormDialog(
    task: Task?,
    categories: List<String>,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, TaskStatus, TaskPriority, String, Long?) -> Unit,
) {
    var title by remember(task?.id) { mutableStateOf(task?.title.orEmpty()) }
    var description by remember(task?.id) { mutableStateOf(task?.description.orEmpty()) }
    var status by remember(task?.id) { mutableStateOf(task?.status ?: TaskStatus.TODO) }
    var priority by remember(task?.id) { mutableStateOf(task?.priority ?: TaskPriority.MEDIUM) }
    var category by remember(task?.id) { mutableStateOf(task?.category.orEmpty()) }
    var dueAt by remember(task?.id) { mutableStateOf(task?.dueAt) }
    var validationError by remember(task?.id) { mutableStateOf<String?>(null) }
    var datePickerVisible by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dueAt)

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (task == null) "Add task" else "Edit task") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                AppTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    label = "Title",
                    placeholder = "What needs to be done?",
                    singleLine = true,
                )
                AppTextField(
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    label = "Description",
                    placeholder = "Add useful details",
                    singleLine = false,
                )
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "Status", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = TaskStatus.entries,
                        selectedItem = status,
                        itemLabel = { it.label() },
                        onItemSelected = { status = it },
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "Priority", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = TaskPriority.entries,
                        selectedItem = priority,
                        itemLabel = { it.label() },
                        onItemSelected = { priority = it },
                    )
                }
                if (categories.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        Text(text = "Choose an existing category", style = MaterialTheme.typography.labelLarge)
                        AppDropdownMenu(
                            items = categories,
                            selectedItem = category.takeIf { it in categories },
                            itemLabel = { it },
                            onItemSelected = { category = it },
                            placeholder = "Select a category",
                        )
                    }
                }
                AppTextField(
                    value = category,
                    onValueChange = { category = it; validationError = null },
                    label = "Category",
                    placeholder = "Create or edit a category",
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                ) {
                    OutlinedButton(onClick = { datePickerVisible = true }) {
                        Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null)
                        Text(
                            text = dueAt?.let { formatTaskDate(it) } ?: "Choose due date",
                            modifier = Modifier.padding(start = AppSpacing.sm),
                        )
                    }
                    if (dueAt != null) {
                        TextButton(onClick = { dueAt = null }) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = null)
                            Text(text = "Clear", modifier = Modifier.padding(start = AppSpacing.xs))
                        }
                    }
                }
                validationError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    validationError = when {
                        title.isBlank() -> "Enter a task title."
                        title.trim().length > 200 -> "Task titles must be 200 characters or fewer."
                        description.length > 5000 -> "Descriptions must be 5,000 characters or fewer."
                        category.trim().length > 120 -> "Categories must be 120 characters or fewer."
                        else -> null
                    }
                    if (validationError == null) {
                        onSave(title, description, status, priority, category, dueAt)
                    }
                },
            ) {
                Text(if (saving) "Saving…" else "Save task")
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )

    if (datePickerVisible) {
        DatePickerDialog(
            onDismissRequest = { datePickerVisible = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dueAt = datePickerState.selectedDateMillis
                        datePickerVisible = false
                    },
                ) {
                    Icon(imageVector = Icons.Filled.Check, contentDescription = null)
                    Text(text = "Set date", modifier = Modifier.padding(start = AppSpacing.xs))
                }
            },
            dismissButton = {
                TextButton(onClick = { datePickerVisible = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun TaskStatus.label(): String = name.toReadableLabel()

private fun TaskPriority.label(): String = name.toReadableLabel()

private fun String.toReadableLabel(): String = lowercase().replace('_', ' ').replaceFirstChar(Char::uppercase)

private const val ALL_STATUSES = "All statuses"
private const val ALL_PRIORITIES = "All priorities"
private const val ALL_CATEGORIES = "All categories"