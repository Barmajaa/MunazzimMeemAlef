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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateIdeaUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteIdeaUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.UpdateIdeaUseCase
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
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
import com.barmajaa.munazzimmeemalef.presentation.components.AppLoadingState
import com.barmajaa.munazzimmeemalef.presentation.components.AppSearchBar
import com.barmajaa.munazzimmeemalef.presentation.components.AppTextField
import com.barmajaa.munazzimmeemalef.presentation.components.onCreateShortcut
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
internal fun IdeasScreen(repository: IdeaRepository) {
    var ideas by remember { mutableStateOf(emptyList<Idea>()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var operationSuccess by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<IdeaStatus?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf(IdeaSortOrder.RecentlyUpdated) }
    var selectedIdeaId by remember { mutableStateOf<String?>(null) }
    var ideaFormVisible by remember { mutableStateOf(false) }
    var ideaBeingEdited by remember { mutableStateOf<Idea?>(null) }
    var ideaToDelete by remember { mutableStateOf<Idea?>(null) }
    val shortcutFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val createIdea = remember(repository) { CreateIdeaUseCase(repository) }
    val updateIdea = remember(repository) { UpdateIdeaUseCase(repository) }
    val deleteIdeaUseCase = remember(repository) { DeleteIdeaUseCase(repository) }

    fun refreshIdeas() {
        scope.launch {
            isLoading = true
            loadError = null
            try {
                ideas = repository.getAll()
            } catch (exception: Exception) {
                loadError = "تعذّر تحميل الأفكار. يُرجى المحاولة مجددًا."
            } finally {
                isLoading = false
            }
        }
    }

    fun saveIdea(idea: Idea, onSuccess: () -> Unit = {}) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                val isUpdate = ideas.any { it.id == idea.id }
                if (isUpdate) updateIdea(idea) else createIdea(idea)
                ideas = repository.getAll()
                operationSuccess = if (isUpdate) "تم تحديث الفكرة." else "تمت إضافة الفكرة."
                onSuccess()
            } catch (exception: Exception) {
                operationError = "تعذّر حفظ الفكرة. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    fun deleteIdea(idea: Idea) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                deleteIdeaUseCase(idea.id)
                ideas = repository.getAll()
                if (selectedIdeaId == idea.id) selectedIdeaId = null
                if (selectedCategory.equals(idea.category, ignoreCase = true) &&
                    ideas.none { it.category.equals(selectedCategory, ignoreCase = true) }
                ) {
                    selectedCategory = null
                }
                ideaToDelete = null
                operationSuccess = "تم حذف الفكرة."
            } catch (exception: Exception) {
                operationError = "تعذّر حذف الفكرة. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    LaunchedEffect(shortcutFocusRequester) {
        shortcutFocusRequester.requestFocus()
    }

    LaunchedEffect(repository) {
        refreshIdeas()
    }

    val categories = remember(ideas) {
        ideas.mapNotNull { it.category?.takeIf(String::isNotBlank) }
            .distinctBy(String::lowercase)
            .sortedBy(String::lowercase)
    }
    val visibleIdeas = remember(ideas, searchQuery, selectedStatus, selectedCategory, sortOrder) {
        filterAndSortIdeas(
            ideas = ideas,
            query = searchQuery,
            status = selectedStatus,
            category = selectedCategory,
            sortOrder = sortOrder,
        )
    }
    val selectedIdea = ideas.firstOrNull { it.id == selectedIdeaId }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(shortcutFocusRequester)
            .onCreateShortcut {
                ideaBeingEdited = null
                ideaFormVisible = true
            }
            .focusable(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xl),
    ) {
        if (selectedIdea == null) {
            IdeasListHeader(onAddIdea = {
                ideaBeingEdited = null
                ideaFormVisible = true
            })

            operationError?.let { AppFeedbackMessage(message = it, isError = true) }
            operationSuccess?.let { AppFeedbackMessage(message = it, isError = false) }

            if (isLoading) {
                AppLoadingState(message = "جارٍ تحميل الأفكار…")
            } else if (loadError != null && ideas.isEmpty()) {
                AppErrorState(
                    title = "تعذّر عرض الأفكار",
                    description = loadError.orEmpty(),
                    actionLabel = "إعادة المحاولة",
                    onAction = ::refreshIdeas,
                )
            } else {
                AppSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "ابحث في الأفكار أو أوصافها أو تصنيفاتها",
                )
                IdeaFilterControls(
                    categories = categories,
                    selectedStatus = selectedStatus,
                    selectedCategory = selectedCategory,
                    sortOrder = sortOrder,
                    onStatusSelected = { selectedStatus = it },
                    onCategorySelected = { selectedCategory = it },
                    onSortOrderSelected = { sortOrder = it },
                )

                if (loadError != null) {
                    Text(text = loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                }

                if (visibleIdeas.isEmpty()) {
                    EmptyState(
                        icon = com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute.Ideas.icon,
                        title = if (ideas.isEmpty()) "لا توجد أفكار بعد" else "لا توجد أفكار مطابقة",
                        description = if (ideas.isEmpty()) {
                            "دوّن فكرة جديدة لتحتفظ بها وتعود إليها لاحقًا."
                        } else {
                            "غيّر كلمات البحث أو عوامل التصفية للعثور على فكرة."
                        },
                        actionLabel = if (ideas.isEmpty()) "إضافة فكرة" else null,
                        onAction = if (ideas.isEmpty()) {
                            {
                                ideaBeingEdited = null
                                ideaFormVisible = true
                            }
                        } else {
                            null
                        },
                    )
                } else {
                    Text(
                        text = "${visibleIdeas.size} فكرة",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                        visibleIdeas.forEach { idea ->
                            IdeaCard(
                                idea = idea,
                                enabled = !isSaving,
                                onOpen = { selectedIdeaId = idea.id },
                                onEdit = {
                                    ideaBeingEdited = idea
                                    ideaFormVisible = true
                                },
                                onDelete = { ideaToDelete = idea },
                            )
                        }
                    }
                }
            }
        } else {
            IdeaDetailsScreen(
                idea = selectedIdea,
                onBack = { selectedIdeaId = null },
                onEdit = {
                    ideaBeingEdited = selectedIdea
                    ideaFormVisible = true
                },
                onDelete = { ideaToDelete = selectedIdea },
                onStatusSelected = { status ->
                    saveIdea(selectedIdea.copy(status = status, updatedAt = maxOf(currentTimeMillis(), selectedIdea.updatedAt)))
                },
                enabled = !isSaving,
            )
            operationError?.let { AppFeedbackMessage(message = it, isError = true) }
            operationSuccess?.let { AppFeedbackMessage(message = it, isError = false) }
        }
    }

    if (ideaFormVisible) {
        IdeaFormDialog(
            idea = ideaBeingEdited,
            categories = categories,
            saving = isSaving,
            operationError = operationError,
            onDismiss = {
                ideaFormVisible = false
                ideaBeingEdited = null
            },
            onSave = { title, description, status, category ->
                val now = currentTimeMillis()
                val existing = ideaBeingEdited
                val idea = Idea(
                    id = existing?.id ?: "idea-$now-${Random.nextInt()}",
                    title = title.trim(),
                    description = description.trim().takeIf(String::isNotEmpty),
                    status = status,
                    category = category.trim().takeIf(String::isNotEmpty),
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = maxOf(now, existing?.updatedAt ?: now),
                )
                saveIdea(idea) {
                    ideaFormVisible = false
                    ideaBeingEdited = null
                    if (existing != null) selectedIdeaId = existing.id
                }
            },
        )
    }

    AppConfirmationDialog(
        visible = ideaToDelete != null,
        title = "هل تريد حذف الفكرة؟",
        message = ideaToDelete?.let { "سيُحذف «${it.title}» نهائيًا." }.orEmpty(),
        confirmText = "حذف",
        dismissText = "الاحتفاظ بالفكرة",
        destructive = true,
        errorMessage = operationError,
        onConfirm = { ideaToDelete?.let(::deleteIdea) },
        onDismissRequest = { ideaToDelete = null },
    )
}

@Composable
private fun IdeasListHeader(onAddIdea: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            PageHeader(
                title = "أفكارك",
                description = "اجمع أفكارك وألهم نفسك وتابع ما ترغب في تنفيذه.",
            )
        }
        AppButton(text = "إضافة فكرة", onClick = onAddIdea, leadingIcon = Icons.Filled.Add)
    }
}

@Composable
private fun IdeaFilterControls(
    categories: List<String>,
    selectedStatus: IdeaStatus?,
    selectedCategory: String?,
    sortOrder: IdeaSortOrder,
    onStatusSelected: (IdeaStatus?) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSortOrderSelected: (IdeaSortOrder) -> Unit,
) {
    val statusOptions = listOf<IdeaStatus?>(null) + IdeaStatus.entries
    val categoryOptions = listOf<String?>(null) + categories

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < AppDimensions.dashboardWideBreakpoint) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    IdeaFilterDropdown(
                        items = statusOptions,
                        selectedItem = selectedStatus,
                        itemLabel = { it?.label() ?: ALL_IDEA_STATUSES },
                        onItemSelected = onStatusSelected,
                        placeholder = ALL_IDEA_STATUSES,
                        modifier = Modifier.weight(1f),
                    )
                    IdeaFilterDropdown(
                        items = categoryOptions,
                        selectedItem = selectedCategory,
                        itemLabel = { it ?: ALL_IDEA_CATEGORIES },
                        onItemSelected = onCategorySelected,
                        placeholder = ALL_IDEA_CATEGORIES,
                        modifier = Modifier.weight(1f),
                    )
                }
                IdeaFilterDropdown(
                    items = IdeaSortOrder.entries,
                    selectedItem = sortOrder,
                    itemLabel = { it.label },
                    onItemSelected = onSortOrderSelected,
                    placeholder = "ترتيب الأفكار",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                IdeaFilterDropdown(
                    items = statusOptions,
                    selectedItem = selectedStatus,
                    itemLabel = { it?.label() ?: ALL_IDEA_STATUSES },
                    onItemSelected = onStatusSelected,
                    placeholder = ALL_IDEA_STATUSES,
                    modifier = Modifier.weight(1f),
                )
                IdeaFilterDropdown(
                    items = categoryOptions,
                    selectedItem = selectedCategory,
                    itemLabel = { it ?: ALL_IDEA_CATEGORIES },
                    onItemSelected = onCategorySelected,
                    placeholder = ALL_IDEA_CATEGORIES,
                    modifier = Modifier.weight(1f),
                )
                IdeaFilterDropdown(
                    items = IdeaSortOrder.entries,
                    selectedItem = sortOrder,
                    itemLabel = { it.label },
                    onItemSelected = onSortOrderSelected,
                    placeholder = "ترتيب الأفكار",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun <T> IdeaFilterDropdown(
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
private fun IdeaCard(
    idea: Idea,
    enabled: Boolean,
    onOpen: () -> Unit,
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
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Text(text = idea.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, localized = false)
                idea.description?.takeIf(String::isNotBlank)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        localized = false,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    IdeaBadge(
                        text = idea.status.label(),
                        background = MaterialTheme.colorScheme.primaryContainer,
                    )
                    idea.category?.let {
                        IdeaBadge(text = it, background = MaterialTheme.colorScheme.surfaceVariant, localized = false)
                    }
                }
                HijriDateText(
                    timestamp = idea.updatedAt,
                    modifier = Modifier.fillMaxWidth(),
                    prefix = "آخر تحديث:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                AppContextMenu(
                    contentDescription = "خيارات الفكرة: ${idea.title}",
                    actions = listOf(
                        AppContextMenuAction("تعديل الفكرة", onEdit),
                        AppContextMenuAction("حذف الفكرة", onDelete),
                    ),
                    enabled = enabled,
                )
            }
        }
    }
}

@Composable
private fun IdeaBadge(text: String, background: androidx.compose.ui.graphics.Color, localized: Boolean = true) {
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
private fun IdeaDetailsScreen(
    idea: Idea,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStatusSelected: (IdeaStatus) -> Unit,
    enabled: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        AppButton(
            text = "العودة إلى الأفكار",
            onClick = onBack,
            leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
            variant = AppButtonVariant.Text,
        )
        PageHeader(title = idea.title, description = "تفاصيل الفكرة وحالتها وتصنيفها", localizedTitle = false)
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.lg),
            ) {
                idea.description?.takeIf(String::isNotBlank)?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyLarge, localized = false)
                }
                IdeaDetailRow(label = "الحالة") {
                    AppDropdownMenu(
                        items = IdeaStatus.entries,
                        selectedItem = idea.status,
                        itemLabel = { it.label() },
                        onItemSelected = onStatusSelected,
                        enabled = enabled,
                    )
                }
                idea.category?.let { category ->
                    IdeaDetailRow(label = "التصنيف") {
                        Text(text = category, style = MaterialTheme.typography.bodyLarge, localized = false)
                    }
                }
                IdeaDetailRow(label = "تاريخ الإضافة") {
                    HijriDateText(
                        timestamp = idea.createdAt,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                IdeaDetailRow(label = "آخر تحديث") {
                    HijriDateText(
                        timestamp = idea.updatedAt,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppButton(
                        text = "تعديل الفكرة",
                        onClick = onEdit,
                        leadingIcon = Icons.Filled.Edit,
                        enabled = enabled,
                    )
                    AppButton(
                        text = "حذف الفكرة",
                        onClick = onDelete,
                        leadingIcon = Icons.Filled.Delete,
                        variant = AppButtonVariant.Outlined,
                        enabled = enabled,
                    )
                }
            }
        }
    }
}

@Composable
private fun IdeaDetailRow(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Composable
private fun IdeaFormDialog(
    idea: Idea?,
    categories: List<String>,
    saving: Boolean,
    operationError: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, IdeaStatus, String) -> Unit,
) {
    var title by remember(idea?.id) { mutableStateOf(idea?.title.orEmpty()) }
    var description by remember(idea?.id) { mutableStateOf(idea?.description.orEmpty()) }
    var status by remember(idea?.id) { mutableStateOf(idea?.status ?: IdeaStatus.CAPTURED) }
    var category by remember(idea?.id) { mutableStateOf(idea?.category.orEmpty()) }
    var validationError by remember(idea?.id) { mutableStateOf<String?>(null) }
    val titleError = if (validationError == null) null else when {
        title.isBlank() -> "يرجى إدخال عنوان للفكرة."
        title.trim().length > 200 -> "يجب ألا يتجاوز عنوان الفكرة ٢٠٠ حرف."
        else -> null
    }
    val descriptionError = if (validationError != null && description.length > 10000) {
        "يجب ألا يتجاوز وصف الفكرة ١٠٠٠٠ حرف."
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
        title = { Text(if (idea == null) "إضافة فكرة" else "تعديل الفكرة") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                operationError?.let { AppFeedbackMessage(message = it, isError = true) }
                AppTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    label = "العنوان",
                    placeholder = "ما الفكرة التي تريد تدوينها؟",
                    errorMessage = titleError,
                    enabled = !saving,
                    singleLine = true,
                )
                AppTextField(
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    label = "الوصف",
                    placeholder = "أضف تفاصيل تساعدك على تذكرها",
                    errorMessage = descriptionError,
                    enabled = !saving,
                    singleLine = false,
                )
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "الحالة", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = IdeaStatus.entries,
                        selectedItem = status,
                        itemLabel = { it.label() },
                        onItemSelected = { status = it },
                        enabled = !saving,
                    )
                }
                if (categories.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        Text(text = "اختر تصنيفًا موجودًا", style = MaterialTheme.typography.labelLarge)
                        AppDropdownMenu(
                            items = categories,
                            selectedItem = category.takeIf { it in categories },
                            itemLabel = { it },
                            onItemSelected = { category = it; validationError = null },
                            placeholder = "اختر تصنيفًا",
                            enabled = !saving,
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
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    validationError = when {
                        title.isBlank() -> "يرجى إدخال عنوان للفكرة."
                        title.trim().length > 200 -> "يجب ألا يتجاوز عنوان الفكرة ٢٠٠ حرف."
                        description.length > 10000 -> "يجب ألا يتجاوز وصف الفكرة ١٠٠٠٠ حرف."
                        category.trim().length > 120 -> "يجب ألا يتجاوز التصنيف ١٢٠ حرفًا."
                        else -> null
                    }
                    if (validationError == null) onSave(title, description, status, category)
                },
            ) {
                Text(if (saving) "جارٍ الحفظ…" else "حفظ الفكرة")
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) {
                Text("إلغاء")
            }
        },
    )
}

private const val ALL_IDEA_STATUSES = "جميع الحالات"
private const val ALL_IDEA_CATEGORIES = "جميع التصنيفات"