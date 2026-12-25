package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateTaskUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteTaskUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.GetTasksUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.UpdateTaskUseCase
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.presentation.calendar.HijriDateField
import com.barmajaa.munazzimmeemalef.presentation.calendar.HijriDateText
import com.barmajaa.munazzimmeemalef.presentation.components.AppButton
import com.barmajaa.munazzimmeemalef.presentation.components.AppButtonVariant
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.AppConfirmationDialog
import com.barmajaa.munazzimmeemalef.presentation.components.AppContextMenu
import com.barmajaa.munazzimmeemalef.presentation.components.AppContextMenuAction
import com.barmajaa.munazzimmeemalef.presentation.components.AppDropdownMenu
import com.barmajaa.munazzimmeemalef.presentation.components.AppErrorState
import com.barmajaa.munazzimmeemalef.presentation.components.AppFeedbackMessage
import com.barmajaa.munazzimmeemalef.presentation.components.onCreateShortcut
import com.barmajaa.munazzimmeemalef.presentation.components.AppLoadingState
import com.barmajaa.munazzimmeemalef.presentation.components.AppSearchBar
import com.barmajaa.munazzimmeemalef.presentation.components.AppTextField
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
internal fun TasksScreen(repository: TaskRepository, companyRepository: CompanyRepository) {
    var tasks by remember { mutableStateOf(emptyList<Task>()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var operationSuccess by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<TaskStatus?>(null) }
    var selectedPriority by remember { mutableStateOf<TaskPriority?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf(TaskSortOrder.DueDate) }
    var selectedTaskId by remember { mutableStateOf<String?>(null) }
    var taskFormVisible by remember { mutableStateOf(false) }
    var taskBeingEdited by remember { mutableStateOf<Task?>(null) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }
    val shortcutFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val getTasks = remember(repository) { GetTasksUseCase(repository) }
    val createTask = remember(repository, companyRepository) { CreateTaskUseCase(repository, companyRepository) }
    val updateTask = remember(repository, companyRepository) { UpdateTaskUseCase(repository, companyRepository) }
    val deleteTaskUseCase = remember(repository) { DeleteTaskUseCase(repository) }

    fun refreshTasks() {
        scope.launch {
            isLoading = true
            loadError = null
            try {
                tasks = getTasks()
            } catch (exception: Exception) {
                loadError = "تعذّر تحميل المهام. يُرجى المحاولة مجددًا."
            } finally {
                isLoading = false
            }
        }
    }

    fun saveTask(task: Task, onSuccess: () -> Unit = {}) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                val isUpdate = tasks.any { it.id == task.id }
                if (isUpdate) updateTask(task) else createTask(task)
                tasks = getTasks()
                operationSuccess = if (isUpdate) "تم تحديث المهمة." else "تمت إضافة المهمة."
                onSuccess()
            } catch (exception: Exception) {
                operationError = "تعذّر حفظ المهمة. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    fun deleteTask(task: Task) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                deleteTaskUseCase(task.id)
                tasks = getTasks()
                if (selectedTaskId == task.id) selectedTaskId = null
                taskToDelete = null
                operationSuccess = "تم حذف المهمة."
            } catch (exception: Exception) {
                operationError = "تعذّر حذف المهمة. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    LaunchedEffect(shortcutFocusRequester) {
        shortcutFocusRequester.requestFocus()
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
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(shortcutFocusRequester)
            .onCreateShortcut {
                taskBeingEdited = null
                taskFormVisible = true
            }
            .focusable(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xl),
    ) {
        if (selectedTask == null) {
            TaskListHeader(onAddTask = {
                taskBeingEdited = null
                taskFormVisible = true
            })

            operationError?.let { AppFeedbackMessage(message = it, isError = true) }
            operationSuccess?.let { AppFeedbackMessage(message = it, isError = false) }

            if (isLoading) {
                AppLoadingState(message = "جارٍ تحميل المهام…")
            } else if (loadError != null && tasks.isEmpty()) {
                AppErrorState(
                    title = "تعذّر عرض المهام",
                    description = loadError.orEmpty(),
                    actionLabel = "إعادة المحاولة",
                    onAction = ::refreshTasks,
                )
            } else {
                AppSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "ابحث في المهام أو أوصافها أو تصنيفاتها",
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
                        title = if (tasks.isEmpty()) "لا توجد مهام بعد" else "لا توجد مهام مطابقة",
                        description = if (tasks.isEmpty()) {
                            "أضف مهمة لتنظيم عملك ومتابعة ما يهمك."
                        } else {
                            "غيّر كلمات البحث أو عوامل التصفية للعثور على مهمة."
                        },
                        actionLabel = if (tasks.isEmpty()) "إضافة مهمة" else null,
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
                        text = formatTaskCount(visibleTasks.size),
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
            operationError?.let { AppFeedbackMessage(message = it, isError = true) }
            operationSuccess?.let { AppFeedbackMessage(message = it, isError = false) }
        }
    }

    if (taskFormVisible) {
        TaskFormDialog(
            task = taskBeingEdited,
            categories = categories,
            saving = isSaving,
            operationError = operationError,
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
        title = "هل تريد حذف المهمة؟",
        message = taskToDelete?.let { "سيُحذف «${it.title}» نهائيًا." }.orEmpty(),
        confirmText = "حذف",
        dismissText = "الاحتفاظ بالمهمة",
        destructive = true,
        errorMessage = operationError,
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
                title = "مهامك",
                description = "خطّط لمهامك ورتّب أولوياتك وتابع سير عملك.",
            )
        }
        AppButton(text = "إضافة مهمة", onClick = onAddTask, leadingIcon = Icons.Filled.Add)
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
                        placeholder = "ترتيب المهام",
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
                    placeholder = "ترتيب المهام",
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
                modifier = Modifier.semantics {
                    contentDescription = if (task.status == TaskStatus.DONE) {
                        "إلغاء إنجاز المهمة: ${task.title}"
                    } else {
                        "إنجاز المهمة: ${task.title}"
                    }
                },
                enabled = enabled,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(text = task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, localized = false)
                task.description?.takeIf(String::isNotBlank)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        localized = false,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    TaskBadge(text = task.status.label(), background = MaterialTheme.colorScheme.secondaryContainer)
                    TaskBadge(text = task.priority.label(), background = MaterialTheme.colorScheme.primaryContainer)
                    task.category?.let {
                        TaskBadge(text = it, background = MaterialTheme.colorScheme.surfaceVariant, localized = false)
                    }
                }
                task.dueAt?.let { dueAt ->
                    val overdue = dueAt / 86_400_000L < currentTimeMillis() / 86_400_000L && task.status != TaskStatus.DONE
                    HijriDateText(
                        timestamp = dueAt,
                        modifier = Modifier.fillMaxWidth(),
                        prefix = "موعد الاستحقاق:",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (overdue) appColors.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                AppContextMenu(
                    contentDescription = "خيارات المهمة: ${task.title}",
                    actions = listOf(
                        AppContextMenuAction("تعديل المهمة", onEdit),
                        AppContextMenuAction("حذف المهمة", onDelete),
                    ),
                    enabled = enabled,
                )
            }
        }
    }
}

@Composable
private fun TaskBadge(text: String, background: androidx.compose.ui.graphics.Color, localized: Boolean = true) {
    Surface(color = background, shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            localized = localized,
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
            text = "العودة إلى المهام",
            onClick = onBack,
            leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
            variant = AppButtonVariant.Text,
        )
        PageHeader(title = task.title, description = "تفاصيل المهمة ومستوى إنجازها", localizedTitle = false)
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.lg),
            ) {
                task.description?.takeIf(String::isNotBlank)?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyLarge, localized = false)
                }
                TaskDetailRow(label = "الحالة") {
                    AppDropdownMenu(
                        items = TaskStatus.entries,
                        selectedItem = task.status,
                        itemLabel = { it.label() },
                        onItemSelected = onStatusSelected,
                    )
                }
                TaskDetailRow(label = "الأولوية") {
                    Text(text = task.priority.label(), style = MaterialTheme.typography.bodyLarge)
                }
                task.category?.let { category ->
                    TaskDetailRow(label = "التصنيف") {
                        Text(text = category, style = MaterialTheme.typography.bodyLarge, localized = false)
                    }
                }
                TaskDetailRow(label = "موعد الاستحقاق") {
                    task.dueAt?.let { dueAt ->
                        HijriDateText(
                            timestamp = dueAt,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    } ?: Text("من دون موعد استحقاق", style = MaterialTheme.typography.bodyLarge)
                }
                TaskDetailRow(label = "تاريخ الإنشاء") {
                    HijriDateText(
                        timestamp = task.createdAt,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppButton(text = "تعديل المهمة", onClick = onEdit, leadingIcon = Icons.Filled.Edit)
                    AppButton(
                        text = "حذف المهمة",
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

@Composable
private fun TaskFormDialog(
    task: Task?,
    categories: List<String>,
    saving: Boolean,
    operationError: String?,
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
    val titleError = if (validationError == null) null else when {
        title.isBlank() -> "يرجى إدخال عنوان للمهمة."
        title.trim().length > 200 -> "يجب ألا يتجاوز عنوان المهمة ٢٠٠ حرف."
        else -> null
    }
    val descriptionError = if (validationError != null && description.length > 5000) {
        "يجب ألا يتجاوز الوصف ٥٠٠٠ حرف."
    } else {
        null
    }
    val categoryError = if (validationError != null && category.trim().length > 120) {
        "يجب ألا يتجاوز التصنيف ١٢٠ حرفًا."
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (task == null) "إضافة مهمة" else "تعديل المهمة") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                    operationError?.let { AppFeedbackMessage(message = it, isError = true) }
                    AppTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    label = "العنوان",
                    placeholder = "ما المهمة التي تريد إنجازها؟",
                    errorMessage = titleError,
                    enabled = !saving,
                    singleLine = true,
                )
                AppTextField(
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    label = "الوصف",
                    placeholder = "أضف تفاصيل مفيدة",
                    errorMessage = descriptionError,
                    enabled = !saving,
                    singleLine = false,
                )
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "الحالة", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = TaskStatus.entries,
                        selectedItem = status,
                        itemLabel = { it.label() },
                        onItemSelected = { status = it },
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "الأولوية", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = TaskPriority.entries,
                        selectedItem = priority,
                        itemLabel = { it.label() },
                        onItemSelected = { priority = it },
                    )
                }
                if (categories.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        Text(text = "اختر تصنيفًا موجودًا", style = MaterialTheme.typography.labelLarge)
                        AppDropdownMenu(
                            items = categories,
                            selectedItem = category.takeIf { it in categories },
                            itemLabel = { it },
                            onItemSelected = { category = it },
                            placeholder = "اختر تصنيفًا",
                        )
                    }
                }
                AppTextField(
                    value = category,
                    onValueChange = { category = it; validationError = null },
                    label = "التصنيف",
                    placeholder = "أنشئ تصنيفًا أو عدّله",
                    errorMessage = categoryError,
                    enabled = !saving,
                    singleLine = true,
                )
                HijriDateField(
                    timestamp = dueAt,
                    label = "موعد الاستحقاق",
                    placeholder = "اختر التاريخ الهجري",
                    enabled = !saving,
                    onDateChange = { dueAt = it; validationError = null },
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    validationError = when {
                        title.isBlank() -> "يرجى إدخال عنوان للمهمة."
                        title.trim().length > 200 -> "يجب ألا يتجاوز عنوان المهمة ٢٠٠ حرف."
                        description.length > 5000 -> "يجب ألا يتجاوز الوصف ٥٠٠٠ حرف."
                        category.trim().length > 120 -> "يجب ألا يتجاوز التصنيف ١٢٠ حرفًا."
                        else -> null
                    }
                    if (validationError == null) {
                        onSave(title, description, status, priority, category, dueAt)
                    }
                },
            ) {
                Text(if (saving) "جارٍ الحفظ…" else "حفظ المهمة")
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) {
                Text("إلغاء")
            }
        },
    )

}

private fun TaskStatus.label(): String = when (this) {
    TaskStatus.TODO -> "لم تبدأ"
    TaskStatus.IN_PROGRESS -> "قيد التنفيذ"
    TaskStatus.DONE -> "مكتملة"
    TaskStatus.CANCELLED -> "ملغاة"
}

private fun TaskPriority.label(): String = when (this) {
    TaskPriority.LOW -> "منخفضة"
    TaskPriority.MEDIUM -> "متوسطة"
    TaskPriority.HIGH -> "عالية"
    TaskPriority.URGENT -> "عاجلة"
}

private fun formatTaskCount(count: Int): String = when (count) {
    0 -> "لا توجد مهام"
    1 -> "مهمة واحدة"
    2 -> "مهمتان"
    in 3..10 -> "$count مهام"
    else -> "$count مهمة"
}

private const val ALL_STATUSES = "جميع الحالات"
private const val ALL_PRIORITIES = "جميع مستويات الأولوية"
private const val ALL_CATEGORIES = "جميع التصنيفات"