package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.application.service.CompanyService
import com.barmajaa.munazzimmeemalef.application.service.IdeaService
import com.barmajaa.munazzimmeemalef.application.service.TaskService
import com.barmajaa.munazzimmeemalef.application.service.TaskProjectService
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.ProjectLifecycleTemplate
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskProject
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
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
import com.barmajaa.munazzimmeemalef.presentation.components.AppHorizontalScrollArea
import com.barmajaa.munazzimmeemalef.presentation.components.AppVerticalScrollArea
import com.barmajaa.munazzimmeemalef.presentation.components.AppTextField
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.rethrowIfCancellation
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
internal fun TasksScreen(
    repository: TaskService,
    companyRepository: CompanyService,
    ideaRepository: IdeaService,
    taskProjectRepository: TaskProjectService,
    isEnglish: Boolean,
) {
    var tasks by remember { mutableStateOf(emptyList<Task>()) }
    var companies by remember { mutableStateOf(emptyList<Company>()) }
    var ideas by remember { mutableStateOf(emptyList<Idea>()) }
    var taskProjects by remember { mutableStateOf(emptyList<TaskProject>()) }
    var selectedTaskProjectId by remember { mutableStateOf<String?>(null) }
    var unlinkedMethodology by remember { mutableStateOf(TaskManagementMethodology.KANBAN) }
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
    var isBoardView by remember { mutableStateOf(true) }
    var draggedTaskId by remember { mutableStateOf<String?>(null) }
    var taskFormVisible by remember { mutableStateOf(false) }
    var taskBeingEdited by remember { mutableStateOf<Task?>(null) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }
    var taskProjectFormVisible by remember { mutableStateOf(false) }
    var taskProjectBeingEdited by remember { mutableStateOf<TaskProject?>(null) }
    val shortcutFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    fun refreshTasks() {
        scope.launch {
            isLoading = true
            loadError = null
            try {
                tasks = repository.getAll()
                companies = companyRepository.getAll()
                ideas = ideaRepository.getAll()
                taskProjects = taskProjectRepository.getAll()
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
                loadError = "تعذّر تحميل المهام. يُرجى المحاولة مجددًا."
            } finally {
                isLoading = false
            }
        }
    }

    fun saveTaskProject(input: TaskProjectEditorInput) {
        val existingTaskProject = taskProjectBeingEdited
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                val now = currentTimeMillis()
                val companyId = when (input.companyAssociation) {
                    TaskProjectAssociationOption.Unlinked -> null
                    TaskProjectAssociationOption.Existing -> input.companyId
                        ?: error("An existing company must be selected")
                    TaskProjectAssociationOption.New -> {
                        val existingCompany = companies.firstOrNull {
                            it.name.equals(input.newCompanyName.trim(), ignoreCase = true)
                        }
                        existingCompany?.id ?: companyRepository.create(
                            Company(
                                id = "company-$now-${Random.nextInt()}",
                                name = input.newCompanyName.trim(),
                                createdAt = now,
                                updatedAt = now,
                            ),
                        ).id
                    }
                }
                val ideaId = when (input.ideaAssociation) {
                    TaskProjectAssociationOption.Unlinked -> null
                    TaskProjectAssociationOption.Existing -> input.ideaId
                        ?: error("An existing idea must be selected")
                    TaskProjectAssociationOption.New -> ideaRepository.create(
                        Idea(
                            id = "idea-$now-${Random.nextInt()}",
                            title = input.newIdeaTitle.trim(),
                            createdAt = now,
                            updatedAt = now,
                        ),
                    ).id
                }
                val taskProject = existingTaskProject?.copy(
                    name = input.name.trim(),
                    companyId = companyId,
                    ideaId = ideaId,
                    methodology = input.methodology,
                    updatedAt = maxOf(now, existingTaskProject.updatedAt),
                ) ?: TaskProject(
                    id = "task-project-$now-${Random.nextInt()}",
                    name = input.name.trim(),
                    companyId = companyId,
                    ideaId = ideaId,
                    methodology = input.methodology,
                    createdAt = now,
                    updatedAt = now,
                )
                val lifecycleTasks = if (existingTaskProject == null && input.includeLifecyclePlan) {
                    ProjectLifecycleTemplate.phases
                        .filter { it.id in input.lifecyclePhaseIds }
                        .flatMapIndexed { phaseIndex, phase ->
                            phase.tasks.mapIndexed { taskIndex, taskTemplate ->
                                Task(
                                    id = "task-$now-${Random.nextInt()}-$phaseIndex-$taskIndex",
                                    title = if (isEnglish) taskTemplate.titleEnglish else taskTemplate.titleArabic,
                                    category = if (isEnglish) phase.titleEnglish else phase.titleArabic,
                                    companyId = taskProject.companyId,
                                    taskProjectId = taskProject.id,
                                    createdAt = now,
                                    updatedAt = now,
                                )
                            }
                        }
                } else {
                    emptyList()
                }
                if (existingTaskProject == null) {
                    taskProjectRepository.create(taskProject)
                } else {
                    taskProjectRepository.update(taskProject)
                }
                if (lifecycleTasks.isNotEmpty()) {
                    try {
                        repository.createAll(lifecycleTasks)
                    } catch (exception: Exception) {
                        exception.rethrowIfCancellation()
                        taskProjects = taskProjectRepository.getAll()
                        selectedTaskProjectId = taskProject.id
                        selectedStatus = null
                        selectedPriority = null
                        selectedCategory = null
                        taskProjectFormVisible = false
                        taskProjectBeingEdited = null
                        operationError = "تم إنشاء المشروع، لكن تعذّر إنشاء مهام خطة دورة الحياة. يمكنك إضافتها يدويًا."
                        return@launch
                    }
                }
                tasks = repository.getAll()
                taskProjects = taskProjectRepository.getAll()
                companies = companyRepository.getAll()
                ideas = ideaRepository.getAll()
                selectedTaskProjectId = taskProject.id
                selectedStatus = null
                selectedPriority = null
                selectedCategory = null
                isBoardView = true
                taskProjectFormVisible = false
                taskProjectBeingEdited = null
                operationSuccess = if (existingTaskProject == null) {
                    if (lifecycleTasks.isEmpty()) {
                        "تم إنشاء مشروع المهام."
                    } else {
                        "تم إنشاء مشروع المهام وإضافة مهام خطة دورة الحياة."
                    }
                } else {
                    "تم تحديث إعدادات مشروع المهام."
                }
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
                operationError = "تعذّر حفظ مشروع المهام. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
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
                if (isUpdate) repository.update(task) else repository.create(task)
                tasks = repository.getAll()
                operationSuccess = if (isUpdate) "تم تحديث المهمة." else "تمت إضافة المهمة."
                onSuccess()
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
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
                repository.delete(task.id)
                tasks = repository.getAll()
                if (selectedTaskId == task.id) selectedTaskId = null
                taskToDelete = null
                operationSuccess = "تم حذف المهمة."
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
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

    val selectedTaskProject = taskProjects.firstOrNull { it.id == selectedTaskProjectId }
    val selectedMethodology = selectedTaskProject?.methodology ?: unlinkedMethodology
    val projectTasks = remember(tasks, selectedTaskProjectId) {
        tasks.filter { it.taskProjectId == selectedTaskProjectId }
    }
    val categories = remember(projectTasks) {
        projectTasks.mapNotNull { it.category?.takeIf(String::isNotBlank) }
            .distinct()
            .sortedBy(String::lowercase)
    }
    val visibleTasks = remember(projectTasks, searchQuery, selectedStatus, selectedPriority, selectedCategory, sortOrder) {
        filterAndSortTasks(
            tasks = projectTasks,
            query = searchQuery,
            status = selectedStatus,
            priority = selectedPriority,
            category = selectedCategory,
            sortOrder = sortOrder,
        )
    }
    val selectedTask = projectTasks.firstOrNull { it.id == selectedTaskId }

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
            TaskListHeader(
                methodology = selectedMethodology,
                isEnglish = isEnglish,
                isBoardView = isBoardView,
                canChangeMethodology = selectedTaskProject == null,
                taskProjects = taskProjects,
                companies = companies,
                ideas = ideas,
                selectedTaskProjectId = selectedTaskProjectId,
                onTaskProjectSelected = {
                    selectedTaskProjectId = it
                    isBoardView = true
                    selectedTaskId = null
                    selectedStatus = null
                    selectedPriority = null
                    selectedCategory = null
                },
                onCreateTaskProject = {
                    taskProjectBeingEdited = null
                    taskProjectFormVisible = true
                },
                onEditTaskProjectSettings = {
                    taskProjectBeingEdited = selectedTaskProject
                    taskProjectFormVisible = true
                },
                onMethodologySelected = {
                    unlinkedMethodology = it
                    isBoardView = true
                    selectedStatus = null
                },
                onBoardViewSelected = {
                    selectedStatus = null
                    isBoardView = true
                },
                onListViewSelected = { isBoardView = false },
                onAddTask = {
                    taskBeingEdited = null
                    taskFormVisible = true
                },
            )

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

                if (visibleTasks.isEmpty() && !isBoardView) {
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
                    if (isBoardView) {
                        TaskBoard(
                            tasks = visibleTasks,
                            methodology = selectedMethodology,
                            isEnglish = isEnglish,
                            enabled = !isSaving,
                            draggedTaskId = draggedTaskId,
                            onDraggingTaskChanged = { draggedTaskId = it },
                            onTaskDropped = { taskId, updatedTask ->
                                tasks.firstOrNull { it.id == taskId }?.let { task ->
                                    if (task != updatedTask) {
                                        selectedStatus = null
                                        saveTask(updatedTask.copy(updatedAt = maxOf(currentTimeMillis(), task.updatedAt)))
                                    }
                                }
                            },
                            onOpen = { selectedTaskId = it.id },
                            onToggleComplete = { task, isComplete ->
                                val status = if (isComplete) TaskStatus.DONE else TaskStatus.TODO
                                saveTask(task.copy(status = status, updatedAt = maxOf(currentTimeMillis(), task.updatedAt)))
                            },
                            onEdit = {
                                taskBeingEdited = it
                                taskFormVisible = true
                            },
                            onDelete = { taskToDelete = it },
                        )
                    } else {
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

    if (taskProjectFormVisible) {
        TaskProjectFormDialog(
            taskProject = taskProjectBeingEdited,
            companies = companies,
            ideas = ideas,
            isEnglish = isEnglish,
            saving = isSaving,
            error = operationError,
            onDismiss = {
                if (!isSaving) {
                    taskProjectFormVisible = false
                    taskProjectBeingEdited = null
                }
            },
            onSave = ::saveTaskProject,
        )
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
                    companyId = existing?.companyId ?: selectedTaskProject?.companyId,
                    taskProjectId = existing?.taskProjectId ?: selectedTaskProject?.id,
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
private fun TaskListHeader(
    methodology: TaskManagementMethodology,
    isEnglish: Boolean,
    isBoardView: Boolean,
    canChangeMethodology: Boolean,
    taskProjects: List<TaskProject>,
    companies: List<Company>,
    ideas: List<Idea>,
    selectedTaskProjectId: String?,
    onTaskProjectSelected: (String?) -> Unit,
    onCreateTaskProject: () -> Unit,
    onEditTaskProjectSettings: () -> Unit,
    onMethodologySelected: (TaskManagementMethodology) -> Unit,
    onBoardViewSelected: () -> Unit,
    onListViewSelected: () -> Unit,
    onAddTask: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        TaskProjectSelector(
            taskProjects = taskProjects,
            companies = companies,
            ideas = ideas,
            selectedTaskProjectId = selectedTaskProjectId,
            onTaskProjectSelected = onTaskProjectSelected,
            onCreateTaskProject = onCreateTaskProject,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                PageHeader(
                    title = "مهامك",
                    description = "خطّط لمهامك ورتّب أولوياتك وتابع سير عملك.",
                )
            }
            AppButton(text = "إضافة مهمة", onClick = onAddTask, leadingIcon = Icons.Filled.Add)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Text(
                    text = if (canChangeMethodology) "منهجية المهام غير المرتبطة" else "منهجية مشروع المهام",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                if (canChangeMethodology) {
                    AppDropdownMenu(
                        items = TaskManagementMethodology.entries,
                        selectedItem = methodology,
                        itemLabel = { it.displayName(isEnglish) },
                        onItemSelected = onMethodologySelected,
                        localizeItemLabel = { false },
                    )
                } else {
                    Text(
                        text = methodology.displayName(isEnglish),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    AppButton(
                        text = "إعدادات المشروع",
                        onClick = onEditTaskProjectSettings,
                        variant = AppButtonVariant.Outlined,
                        leadingIcon = Icons.Filled.Edit,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                AppButton(
                    text = "لوحة المهام",
                    onClick = onBoardViewSelected,
                    variant = if (isBoardView) AppButtonVariant.Primary else AppButtonVariant.Outlined,
                )
                AppButton(
                    text = "قائمة المهام",
                    onClick = onListViewSelected,
                    variant = if (isBoardView) AppButtonVariant.Outlined else AppButtonVariant.Primary,
                )
            }
        }
    }
}

@Composable
private fun TaskProjectSelector(
    taskProjects: List<TaskProject>,
    companies: List<Company>,
    ideas: List<Idea>,
    selectedTaskProjectId: String?,
    onTaskProjectSelected: (String?) -> Unit,
    onCreateTaskProject: () -> Unit,
) {
    val companiesById = companies.associateBy(Company::id)
    val ideasById = ideas.associateBy(Idea::id)
    val options = listOf(TaskProjectSelection(id = null, name = "المهام غير المرتبطة بمشروع")) +
        taskProjects.map { taskProject ->
            val companyName = taskProject.companyId?.let(companiesById::get)?.name
            val ideaName = taskProject.ideaId?.let(ideasById::get)?.title
            val associations = listOfNotNull(ideaName, companyName).joinToString(" — ")
            TaskProjectSelection(
                id = taskProject.id,
                name = if (associations.isBlank()) taskProject.name else "${taskProject.name} — $associations",
            )
        }
    val selectedOption = options.firstOrNull { it.id == selectedTaskProjectId } ?: options.first()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        AppDropdownMenu(
            items = options,
            selectedItem = selectedOption,
            itemLabel = { it.name },
            onItemSelected = { onTaskProjectSelected(it.id) },
            localizeItemLabel = { false },
            modifier = Modifier.weight(1f),
        )
        AppButton(
            text = "مشروع مهام جديد",
            onClick = onCreateTaskProject,
            variant = AppButtonVariant.Outlined,
            leadingIcon = Icons.Filled.Add,
        )
    }
}

@Composable
private fun TaskProjectFormDialog(
    taskProject: TaskProject?,
    companies: List<Company>,
    ideas: List<Idea>,
    isEnglish: Boolean,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (TaskProjectEditorInput) -> Unit,
) {
    var name by remember(taskProject?.id) { mutableStateOf(taskProject?.name.orEmpty()) }
    var companyAssociation by remember(taskProject?.id, companies) {
        mutableStateOf(if (taskProject?.companyId == null) TaskProjectAssociationOption.Unlinked else TaskProjectAssociationOption.Existing)
    }
    var companyId by remember(taskProject?.id, companies) {
        mutableStateOf(taskProject?.companyId ?: companies.firstOrNull()?.id)
    }
    var newCompanyName by remember { mutableStateOf("") }
    var ideaAssociation by remember(taskProject?.id, ideas) {
        mutableStateOf(if (taskProject?.ideaId == null) TaskProjectAssociationOption.Unlinked else TaskProjectAssociationOption.Existing)
    }
    var ideaId by remember(taskProject?.id, ideas) {
        mutableStateOf(taskProject?.ideaId ?: ideas.firstOrNull()?.id)
    }
    var newIdeaTitle by remember { mutableStateOf("") }
    var methodology by remember(taskProject?.id) {
        mutableStateOf(taskProject?.methodology ?: TaskManagementMethodology.KANBAN)
    }
    var includeLifecyclePlan by remember(taskProject?.id) { mutableStateOf(false) }
    var lifecyclePhaseIds by remember(taskProject?.id) {
        mutableStateOf(ProjectLifecycleTemplate.recommendedPhaseIds)
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    val companyAssociationOptions = buildList {
        add(TaskProjectAssociationOption.Unlinked)
        if (companies.isNotEmpty()) add(TaskProjectAssociationOption.Existing)
        add(TaskProjectAssociationOption.New)
    }
    val ideaAssociationOptions = buildList {
        add(TaskProjectAssociationOption.Unlinked)
        if (ideas.isNotEmpty()) add(TaskProjectAssociationOption.Existing)
        add(TaskProjectAssociationOption.New)
    }
    val isEditing = taskProject != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "إعدادات مشروع المهام" else "مشروع مهام جديد") },
        text = {
            AppVerticalScrollArea(
                modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                error?.let { AppFeedbackMessage(message = it, isError = true) }
                validationError?.let { AppFeedbackMessage(message = it, isError = true) }
                AppTextField(
                    value = name,
                    onValueChange = { name = it; validationError = null },
                    label = "اسم مشروع المهام",
                    placeholder = "مثال: إطلاق المنتج",
                    enabled = !saving,
                    singleLine = true,
                )
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "ربط المشروع بشركة", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = companyAssociationOptions,
                        selectedItem = companyAssociation,
                        itemLabel = { it.companyLabel() },
                        onItemSelected = { companyAssociation = it; validationError = null },
                    )
                }
                when (companyAssociation) {
                    TaskProjectAssociationOption.Unlinked -> Unit
                    TaskProjectAssociationOption.Existing -> Column(
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        Text(text = "الشركة الحالية", style = MaterialTheme.typography.labelLarge)
                        AppDropdownMenu(
                            items = companies,
                            selectedItem = companies.firstOrNull { it.id == companyId },
                            itemLabel = { it.name },
                            onItemSelected = { companyId = it.id; validationError = null },
                            localizeItemLabel = { false },
                        )
                    }
                    TaskProjectAssociationOption.New -> AppTextField(
                        value = newCompanyName,
                        onValueChange = { newCompanyName = it; validationError = null },
                        label = "اسم الشركة الجديدة",
                        placeholder = "أدخل اسم الشركة",
                        enabled = !saving,
                        singleLine = true,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "ربط المشروع بفكرة", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = ideaAssociationOptions,
                        selectedItem = ideaAssociation,
                        itemLabel = { it.ideaLabel() },
                        onItemSelected = { ideaAssociation = it; validationError = null },
                    )
                }
                when (ideaAssociation) {
                    TaskProjectAssociationOption.Unlinked -> Unit
                    TaskProjectAssociationOption.Existing -> Column(
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                    ) {
                        Text(text = "الفكرة الحالية", style = MaterialTheme.typography.labelLarge)
                        AppDropdownMenu(
                            items = ideas,
                            selectedItem = ideas.firstOrNull { it.id == ideaId },
                            itemLabel = { it.title },
                            onItemSelected = { ideaId = it.id; validationError = null },
                            localizeItemLabel = { false },
                        )
                    }
                    TaskProjectAssociationOption.New -> AppTextField(
                        value = newIdeaTitle,
                        onValueChange = { newIdeaTitle = it; validationError = null },
                        label = "عنوان الفكرة الجديدة",
                        placeholder = "أدخل عنوان الفكرة",
                        enabled = !saving,
                        singleLine = true,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "منهجية إدارة المهام", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = TaskManagementMethodology.entries,
                        selectedItem = methodology,
                        itemLabel = { it.displayName(isEnglish) },
                        onItemSelected = { methodology = it },
                        localizeItemLabel = { false },
                    )
                    Text(
                        text = methodology.description(isEnglish),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!isEditing) {
                    ProjectLifecycleTemplateSelector(
                        isEnglish = isEnglish,
                        enabled = !saving,
                        included = includeLifecyclePlan,
                        selectedPhaseIds = lifecyclePhaseIds,
                        onIncludedChange = { includeLifecyclePlan = it },
                        onSelectedPhaseIdsChange = { lifecyclePhaseIds = it },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    validationError = when {
                        name.isBlank() -> "يرجى إدخال اسم مشروع المهام."
                        name.trim().length > 200 -> "يجب ألا يتجاوز اسم المشروع ٢٠٠ حرف."
                        companyAssociation == TaskProjectAssociationOption.Existing && companyId == null ->
                            "يرجى اختيار شركة موجودة."
                        companyAssociation == TaskProjectAssociationOption.New && newCompanyName.isBlank() ->
                            "يرجى إدخال اسم الشركة الجديدة."
                        companyAssociation == TaskProjectAssociationOption.New && newCompanyName.trim().length > 200 ->
                            "يجب ألا يتجاوز اسم الشركة ٢٠٠ حرف."
                        ideaAssociation == TaskProjectAssociationOption.Existing && ideaId == null ->
                            "يرجى اختيار فكرة موجودة."
                        ideaAssociation == TaskProjectAssociationOption.New && newIdeaTitle.isBlank() ->
                            "يرجى إدخال عنوان الفكرة الجديدة."
                        ideaAssociation == TaskProjectAssociationOption.New && newIdeaTitle.trim().length > 200 ->
                            "يجب ألا يتجاوز عنوان الفكرة ٢٠٠ حرف."
                        else -> null
                    }
                    if (validationError == null) {
                        onSave(
                            TaskProjectEditorInput(
                                name = name,
                                companyAssociation = companyAssociation,
                                companyId = companyId,
                                newCompanyName = newCompanyName,
                                ideaAssociation = ideaAssociation,
                                ideaId = ideaId,
                                newIdeaTitle = newIdeaTitle,
                                methodology = methodology,
                                includeLifecyclePlan = includeLifecyclePlan,
                                lifecyclePhaseIds = lifecyclePhaseIds,
                            ),
                        )
                    }
                },
            ) {
                Text(
                    when {
                        saving -> "جارٍ الحفظ…"
                        isEditing -> "حفظ إعدادات المشروع"
                        else -> "إنشاء مشروع المهام"
                    },
                )
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) { Text("إلغاء") }
        },
    )
}

@Composable
private fun ProjectLifecycleTemplateSelector(
    isEnglish: Boolean,
    enabled: Boolean,
    included: Boolean,
    selectedPhaseIds: Set<String>,
    onIncludedChange: (Boolean) -> Unit,
    onSelectedPhaseIdsChange: (Set<String>) -> Unit,
) {
    val selectedTaskCount = ProjectLifecycleTemplate.phases
        .filter { it.id in selectedPhaseIds }
        .sumOf { it.tasks.size }

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = included,
                onCheckedChange = onIncludedChange,
                enabled = enabled,
                modifier = Modifier.semantics {
                    contentDescription = if (isEnglish) "Add project lifecycle template" else "إضافة قالب دورة حياة المشروع"
                },
            )
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Text(
                    text = if (isEnglish) "Create lifecycle tasks" else "إنشاء مهام دورة حياة المشروع",
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = if (isEnglish) {
                        "Optional: choose only the phases that fit this project."
                    } else {
                        "اختياري: اختر المراحل المناسبة لهذا المشروع فقط؛ لا يلزم تطبيق القائمة كاملة."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (included) {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                TextButton(
                    enabled = enabled,
                    onClick = { onSelectedPhaseIdsChange(ProjectLifecycleTemplate.recommendedPhaseIds) },
                ) {
                    Text(if (isEnglish) "Recommended" else "المراحل الأساسية")
                }
                TextButton(
                    enabled = enabled,
                    onClick = { onSelectedPhaseIdsChange(ProjectLifecycleTemplate.phases.map { it.id }.toSet()) },
                ) {
                    Text(if (isEnglish) "Select all" else "تحديد الكل")
                }
                TextButton(enabled = enabled, onClick = { onSelectedPhaseIdsChange(emptySet()) }) {
                    Text(if (isEnglish) "Clear" else "مسح التحديد")
                }
            }
            Text(
                text = if (isEnglish) {
                    "$selectedTaskCount tasks will be added."
                } else {
                    "سيتم إنشاء $selectedTaskCount مهمة من المراحل المحددة."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ProjectLifecycleTemplate.phases.forEach { phase ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = phase.id in selectedPhaseIds,
                        onCheckedChange = { checked ->
                            onSelectedPhaseIdsChange(
                                if (checked) selectedPhaseIds + phase.id else selectedPhaseIds - phase.id,
                            )
                        },
                        enabled = enabled,
                        modifier = Modifier.semantics {
                            contentDescription = if (isEnglish) {
                                "Select phase: ${phase.titleEnglish}"
                            } else {
                                "اختيار المرحلة: ${phase.titleArabic}"
                            }
                        },
                    )
                    Text(
                        text = if (isEnglish) phase.titleEnglish else phase.titleArabic,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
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
private fun TaskBoard(
    tasks: List<Task>,
    methodology: TaskManagementMethodology,
    isEnglish: Boolean,
    enabled: Boolean,
    draggedTaskId: String?,
    onDraggingTaskChanged: (String?) -> Unit,
    onTaskDropped: (String, Task) -> Unit,
    onOpen: (Task) -> Unit,
    onToggleComplete: (Task, Boolean) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit,
) {
    val appColors = LocalAppColors.current
    val columns = remember(methodology, tasks) { taskBoardColumns(methodology, currentTimeMillis()) }
    val tasksByColumn = remember(tasks, columns) {
        columns.associate { column -> column.id to tasks.filter(column.contains) }
    }
    var dropTargets by remember { mutableStateOf(emptyMap<String, Rect>()) }

    AppHorizontalScrollArea(
        modifier = Modifier.fillMaxWidth(),
        enabled = draggedTaskId == null,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        columns.forEach { column ->
            val columnTasks = tasksByColumn.getValue(column.id)
            Card(
                modifier = Modifier
                    .width(300.dp)
                    .heightIn(min = 380.dp)
                    .onGloballyPositioned { coordinates ->
                        val bounds = coordinates.boundsInRoot()
                        if (dropTargets[column.id] != bounds) {
                            dropTargets = dropTargets + (column.id to bounds)
                        }
                    },
                shape = RoundedCornerShape(AppDimensions.cardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    if (draggedTaskId == null) 1.dp else 2.dp,
                    if (draggedTaskId == null) appColors.border else appColors.primary,
                ),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        Text(
                            text = if (isEnglish) column.englishLabel else column.arabicLabel,
                            localized = false,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        TaskBadge(
                            text = formatTaskCount(columnTasks.size),
                            background = MaterialTheme.colorScheme.secondaryContainer,
                        )
                    }
                    if (columnTasks.isEmpty()) {
                        Text(
                            text = if (draggedTaskId == null) "لا توجد مهام في هذا العمود" else "أفلت المهمة هنا",
                            modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.xl),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            columnTasks.forEach { task ->
                                TaskCard(
                                    task = task,
                                    enabled = enabled,
                                    onOpen = { onOpen(task) },
                                    onToggleComplete = { onToggleComplete(task, it) },
                                    onEdit = { onEdit(task) },
                                    onDelete = { onDelete(task) },
                                    isDragging = draggedTaskId == task.id,
                                    onDragStateChanged = { isDragging, position ->
                                        if (isDragging) {
                                            onDraggingTaskChanged(task.id)
                                        } else {
                                            onDraggingTaskChanged(null)
                                            position?.let { taskBoardColumnAt(it, columns, dropTargets) }
                                                ?.let { onTaskDropped(task.id, it.moveTaskHere(task)) }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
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
    isDragging: Boolean = false,
    onDragStateChanged: ((Boolean, Offset?) -> Unit)? = null,
) {
    val appColors = LocalAppColors.current
    Card(
        onClick = onOpen,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = if (isDragging) 0.65f else 1f },
        shape = RoundedCornerShape(AppDimensions.cardCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, appColors.border),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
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
                Text(
                    text = task.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    localized = false,
                )
                onDragStateChanged?.let { onDragStateChanged ->
                    TaskDragHandle(
                        taskId = task.id,
                        enabled = enabled,
                        onDragStateChanged = onDragStateChanged,
                    )
                }
                AppContextMenu(
                    contentDescription = "خيارات المهمة: ${task.title}",
                    actions = listOf(
                        AppContextMenuAction("تعديل المهمة", onEdit),
                        AppContextMenuAction("حذف المهمة", onDelete),
                    ),
                    enabled = enabled,
                )
            }
            task.description?.takeIf(String::isNotBlank)?.let {
                Text(
                    text = it,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    localized = false,
                )
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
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
    }
}

@Composable
private fun TaskDragHandle(
    taskId: String,
    enabled: Boolean,
    onDragStateChanged: (Boolean, Offset?) -> Unit,
) {
    val currentOnDragStateChanged by rememberUpdatedState(onDragStateChanged)
    var handlePositionInRoot by remember(taskId) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .size(40.dp)
            .onGloballyPositioned { coordinates ->
                val position = coordinates.positionInRoot()
                if (handlePositionInRoot != position) handlePositionInRoot = position
            }
            .semantics { contentDescription = "اسحب المهمة لنقلها إلى حالة أخرى" }
            .pointerInput(taskId, enabled) {
                if (enabled) {
                    var pointerPositionInRoot = Offset.Zero
                    detectDragGestures(
                        onDragStart = { offset ->
                            pointerPositionInRoot = handlePositionInRoot + offset
                            currentOnDragStateChanged(true, null)
                        },
                        onDragEnd = { currentOnDragStateChanged(false, pointerPositionInRoot) },
                        onDragCancel = { currentOnDragStateChanged(false, null) },
                    ) { change, _ ->
                        pointerPositionInRoot = handlePositionInRoot + change.position
                        change.consume()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.DragHandle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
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
            AppVerticalScrollArea(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp),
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

private fun taskBoardColumnAt(
    position: Offset,
    columns: List<TaskBoardColumn>,
    dropTargets: Map<String, Rect>,
): TaskBoardColumn? = columns.firstOrNull { column -> dropTargets[column.id]?.contains(position) == true }

private enum class TaskProjectAssociationOption {
    Unlinked,
    Existing,
    New,
}

private fun TaskProjectAssociationOption.companyLabel(): String = when (this) {
    TaskProjectAssociationOption.Unlinked -> "بلا ارتباط بشركة"
    TaskProjectAssociationOption.Existing -> "شركة موجودة"
    TaskProjectAssociationOption.New -> "شركة جديدة"
}

private fun TaskProjectAssociationOption.ideaLabel(): String = when (this) {
    TaskProjectAssociationOption.Unlinked -> "بلا ارتباط بفكرة"
    TaskProjectAssociationOption.Existing -> "فكرة موجودة"
    TaskProjectAssociationOption.New -> "فكرة جديدة"
}

private data class TaskProjectEditorInput(
    val name: String,
    val companyAssociation: TaskProjectAssociationOption,
    val companyId: String?,
    val newCompanyName: String,
    val ideaAssociation: TaskProjectAssociationOption,
    val ideaId: String?,
    val newIdeaTitle: String,
    val methodology: TaskManagementMethodology,
    val includeLifecyclePlan: Boolean,
    val lifecyclePhaseIds: Set<String>,
)

private data class TaskProjectSelection(
    val id: String?,
    val name: String,
)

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