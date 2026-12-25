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
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateCompanyUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateJobUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteJobUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.GetJobsUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.UpdateJobUseCase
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
internal fun JobsScreen(
    repository: JobRepository,
    companyRepository: CompanyRepository,
) {
    var jobs by remember { mutableStateOf(emptyList<Job>()) }
    var companies by remember { mutableStateOf(emptyList<Company>()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var operationSuccess by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<JobStatus?>(null) }
    var selectedCompanyId by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf(JobSortOrder.RecentlyUpdated) }
    var selectedJobId by remember { mutableStateOf<String?>(null) }
    var formVisible by remember { mutableStateOf(false) }
    var jobBeingEdited by remember { mutableStateOf<Job?>(null) }
    var jobToDelete by remember { mutableStateOf<Job?>(null) }
    val shortcutFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val getJobs = remember(repository) { GetJobsUseCase(repository) }
    val createCompany = remember(companyRepository) { CreateCompanyUseCase(companyRepository) }
    val createJob = remember(repository, companyRepository) { CreateJobUseCase(repository, companyRepository) }
    val updateJobUseCase = remember(repository, companyRepository) { UpdateJobUseCase(repository, companyRepository) }
    val deleteJobUseCase = remember(repository) { DeleteJobUseCase(repository) }

    fun refreshJobs() {
        scope.launch {
            isLoading = true
            loadError = null
            try {
                jobs = getJobs()
                companies = companyRepository.getAll()
            } catch (exception: Exception) {
                loadError = "تعذّر تحميل الفرص المهنية. يُرجى المحاولة مجددًا."
            } finally {
                isLoading = false
            }
        }
    }

    fun saveJob(job: Job, companyName: String, onSuccess: () -> Unit = {}) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                val isUpdate = jobs.any { it.id == job.id }
                val normalizedCompanyName = companyName.trim()
                val company = if (normalizedCompanyName.isBlank()) {
                    null
                } else {
                    companyRepository.getAll().firstOrNull {
                        it.name.equals(normalizedCompanyName, ignoreCase = true)
                    } ?: run {
                        val now = currentTimeMillis()
                        val newCompany = Company(
                            id = "company-$now-${Random.nextInt()}",
                            name = normalizedCompanyName,
                            createdAt = now,
                            updatedAt = now,
                        )
                        createCompany(newCompany)
                        newCompany
                    }
                }
                val jobWithCompany = job.copy(companyId = company?.id)
                if (isUpdate) updateJobUseCase(jobWithCompany) else createJob(jobWithCompany)
                jobs = getJobs()
                companies = companyRepository.getAll()
                operationSuccess = if (isUpdate) "تم تحديث الفرصة المهنية." else "تمت إضافة الفرصة المهنية."
                onSuccess()
            } catch (exception: Exception) {
                operationError = "تعذّر حفظ الفرصة المهنية. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    fun deleteJob(job: Job) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                deleteJobUseCase(job.id)
                jobs = getJobs()
                if (selectedJobId == job.id) selectedJobId = null
                jobToDelete = null
                if (selectedCompanyId != null && jobs.none { it.companyId == selectedCompanyId }) {
                    selectedCompanyId = null
                }
                operationSuccess = "تم حذف الفرصة المهنية."
            } catch (exception: Exception) {
                operationError = "تعذّر حذف الفرصة المهنية. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    fun updateJobStatus(job: Job, status: JobStatus) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                val now = currentTimeMillis()
                updateJobUseCase(
                    job.copy(
                        status = status,
                        appliedAt = job.appliedAt ?: if (status == JobStatus.SAVED) null else now,
                        updatedAt = maxOf(now, job.updatedAt),
                    ),
                )
                jobs = repository.getAll()
                operationSuccess = "تم تحديث حالة الفرصة المهنية."
            } catch (exception: Exception) {
                operationError = "تعذّر تحديث حالة الطلب. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    LaunchedEffect(shortcutFocusRequester) {
        shortcutFocusRequester.requestFocus()
    }

    LaunchedEffect(repository, companyRepository) {
        refreshJobs()
    }

    val companyNames = remember(companies) { companies.associate { it.id to it.name } }
    val visibleJobs = remember(jobs, companyNames, searchQuery, selectedStatus, selectedCompanyId, sortOrder) {
        filterAndSortJobs(
            jobs = jobs,
            companyNames = companyNames,
            query = searchQuery,
            status = selectedStatus,
            companyId = selectedCompanyId,
            sortOrder = sortOrder,
        )
    }
    val selectedJob = jobs.firstOrNull { it.id == selectedJobId }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(shortcutFocusRequester)
            .onCreateShortcut {
                jobBeingEdited = null
                formVisible = true
            }
            .focusable(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xl),
    ) {
        if (selectedJob == null) {
            JobsListHeader(onAddJob = {
                jobBeingEdited = null
                formVisible = true
            })

            operationError?.let { AppFeedbackMessage(message = it, isError = true) }
            operationSuccess?.let { AppFeedbackMessage(message = it, isError = false) }

            if (isLoading) {
                AppLoadingState(message = "جارٍ تحميل الفرص المهنية…")
            } else if (loadError != null && jobs.isEmpty()) {
                AppErrorState(
                    title = "تعذّر عرض الفرص المهنية",
                    description = loadError.orEmpty(),
                    actionLabel = "إعادة المحاولة",
                    onAction = ::refreshJobs,
                )
            } else {
                AppSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "ابحث عن وظيفة أو شركة أو موقع",
                )
                JobFilterControls(
                    companies = companies,
                    selectedStatus = selectedStatus,
                    selectedCompanyId = selectedCompanyId,
                    sortOrder = sortOrder,
                    onStatusSelected = { selectedStatus = it },
                    onCompanySelected = { selectedCompanyId = it },
                    onSortOrderSelected = { sortOrder = it },
                )

                if (loadError != null) {
                    Text(text = loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                }

                if (visibleJobs.isEmpty()) {
                    EmptyState(
                        icon = com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute.Jobs.icon,
                        title = if (jobs.isEmpty()) "لا توجد فرص مهنية بعد" else "لا توجد فرص مطابقة",
                        description = if (jobs.isEmpty()) {
                            "أضف فرصة مهنية لتتابع تفاصيلها وحالة طلبك ومواعيد المتابعة."
                        } else {
                            "غيّر كلمات البحث أو عوامل التصفية للعثور على فرصة مناسبة."
                        },
                        actionLabel = if (jobs.isEmpty()) "إضافة فرصة مهنية" else null,
                        onAction = if (jobs.isEmpty()) {
                            {
                                jobBeingEdited = null
                                formVisible = true
                            }
                        } else {
                            null
                        },
                    )
                } else {
                    Text(
                        text = "${visibleJobs.size} من ${jobs.size} فرص مهنية",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    visibleJobs.forEach { job ->
                        JobCard(
                            job = job,
                            companyName = job.companyId?.let(companyNames::get),
                            enabled = !isSaving,
                            onOpen = { selectedJobId = job.id },
                            onEdit = {
                                jobBeingEdited = job
                                formVisible = true
                            },
                            onDelete = { jobToDelete = job },
                        )
                    }
                }
            }
        } else {
            JobDetailsScreen(
                job = selectedJob,
                companyName = selectedJob.companyId?.let(companyNames::get),
                enabled = !isSaving,
                onBack = { selectedJobId = null },
                onEdit = {
                    jobBeingEdited = selectedJob
                    formVisible = true
                },
                onDelete = { jobToDelete = selectedJob },
                onStatusSelected = { status -> updateJobStatus(selectedJob, status) },
            )
            operationError?.let { AppFeedbackMessage(message = it, isError = true) }
            operationSuccess?.let { AppFeedbackMessage(message = it, isError = false) }
        }
    }

    if (formVisible) {
        JobFormDialog(
            job = jobBeingEdited,
            companyName = jobBeingEdited?.companyId?.let(companyNames::get).orEmpty(),
            saving = isSaving,
            operationError = operationError,
            onDismiss = {
                formVisible = false
                jobBeingEdited = null
            },
            onSave = { title, company, description, status, location, postingUrl, appliedAt, followUpAt ->
                val now = currentTimeMillis()
                val existing = jobBeingEdited
                val job = Job(
                    id = existing?.id ?: "job-$now-${Random.nextInt()}",
                    title = title.trim(),
                    description = description.trim().takeIf(String::isNotEmpty),
                    status = status,
                    location = location.trim().takeIf(String::isNotEmpty),
                    postingUrl = postingUrl.trim().takeIf(String::isNotEmpty),
                    appliedAt = appliedAt ?: if (status == JobStatus.SAVED) null else now,
                    followUpAt = followUpAt,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = maxOf(now, existing?.updatedAt ?: now),
                )
                saveJob(job, company) {
                    formVisible = false
                    jobBeingEdited = null
                    if (existing != null) selectedJobId = existing.id
                }
            },
        )
    }

    AppConfirmationDialog(
        visible = jobToDelete != null,
        title = "هل تريد حذف الفرصة المهنية؟",
        message = jobToDelete?.let { "سيُحذف «${it.title}» نهائيًا." }.orEmpty(),
        confirmText = "حذف",
        dismissText = "الاحتفاظ بالفرصة",
        destructive = true,
        errorMessage = operationError,
        onConfirm = { jobToDelete?.let(::deleteJob) },
        onDismissRequest = { jobToDelete = null },
    )
}

@Composable
private fun JobsListHeader(onAddJob: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            PageHeader(
                title = "فرصك المهنية",
                description = "نظّم بحثك عن عمل وتابع طلبات التقديم خطوة بخطوة.",
            )
        }
        AppButton(text = "إضافة فرصة", onClick = onAddJob, leadingIcon = Icons.Filled.Add)
    }
}

@Composable
private fun JobFilterControls(
    companies: List<Company>,
    selectedStatus: JobStatus?,
    selectedCompanyId: String?,
    sortOrder: JobSortOrder,
    onStatusSelected: (JobStatus?) -> Unit,
    onCompanySelected: (String?) -> Unit,
    onSortOrderSelected: (JobSortOrder) -> Unit,
) {
    val statusOptions = listOf<JobStatus?>(null) + JobStatus.entries
    val companyOptions = listOf<Company?>(null) + companies

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < AppDimensions.dashboardWideBreakpoint) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    JobFilterDropdown(
                        items = statusOptions,
                        selectedItem = selectedStatus,
                        itemLabel = { it?.label() ?: ALL_JOB_STATUSES },
                        onItemSelected = onStatusSelected,
                        modifier = Modifier.weight(1f),
                    )
                    JobFilterDropdown(
                        items = companyOptions,
                        selectedItem = companyOptions.firstOrNull { it?.id == selectedCompanyId },
                        itemLabel = { it?.name ?: ALL_JOB_COMPANIES },
                        onItemSelected = { onCompanySelected(it?.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
                JobFilterDropdown(
                    items = JobSortOrder.entries,
                    selectedItem = sortOrder,
                    itemLabel = { it.label },
                    onItemSelected = onSortOrderSelected,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                JobFilterDropdown(
                    items = statusOptions,
                    selectedItem = selectedStatus,
                    itemLabel = { it?.label() ?: ALL_JOB_STATUSES },
                    onItemSelected = onStatusSelected,
                    modifier = Modifier.weight(1f),
                )
                JobFilterDropdown(
                    items = companyOptions,
                    selectedItem = companyOptions.firstOrNull { it?.id == selectedCompanyId },
                    itemLabel = { it?.name ?: ALL_JOB_COMPANIES },
                    onItemSelected = { onCompanySelected(it?.id) },
                    modifier = Modifier.weight(1f),
                )
                JobFilterDropdown(
                    items = JobSortOrder.entries,
                    selectedItem = sortOrder,
                    itemLabel = { it.label },
                    onItemSelected = onSortOrderSelected,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun <T> JobFilterDropdown(
    items: List<T>,
    selectedItem: T?,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    localizeItemLabel: (T) -> Boolean = { it == null || it !is Company },
) {
    AppDropdownMenu(
        items = items,
        selectedItem = selectedItem,
        itemLabel = itemLabel,
        onItemSelected = onItemSelected,
        modifier = modifier,
        placeholder = itemLabel(selectedItem ?: items.first()),
        localizeItemLabel = localizeItemLabel,
    )
}

@Composable
private fun JobCard(
    job: Job,
    companyName: String?,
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
                Text(text = job.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, localized = false)
                Text(
                    text = companyName ?: "شركة غير محددة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    localized = companyName == null,
                )
                job.description?.takeIf(String::isNotBlank)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        localized = false,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    JobBadge(text = job.status.label())
                    job.location?.let { JobBadge(text = it, localized = false) }
                }
                job.followUpAt?.let {
                    HijriDateText(
                        timestamp = it,
                        modifier = Modifier.fillMaxWidth(),
                        prefix = "المتابعة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                AppContextMenu(
                    contentDescription = "خيارات الفرصة المهنية: ${job.title}",
                    actions = listOf(
                        AppContextMenuAction("تعديل الفرصة", onEdit),
                        AppContextMenuAction("حذف الفرصة", onDelete),
                    ),
                    enabled = enabled,
                )
            }
        }
    }
}

@Composable
private fun JobBadge(text: String, localized: Boolean = true) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            localized = localized,
        )
    }
}

@Composable
private fun JobDetailsScreen(
    job: Job,
    companyName: String?,
    enabled: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStatusSelected: (JobStatus) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        AppButton(
            text = "العودة إلى الفرص المهنية",
            onClick = onBack,
            leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
            variant = AppButtonVariant.Text,
        )
        PageHeader(title = job.title, description = "تفاصيل الفرصة المهنية ومتابعة طلب التقديم", localizedTitle = false)
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.lg),
            ) {
                job.description?.takeIf(String::isNotBlank)?.let {
                    Text(text = it, style = MaterialTheme.typography.bodyLarge, localized = false)
                }
                JobDetailRow(label = "الشركة") {
                    Text(text = companyName ?: "غير محددة", style = MaterialTheme.typography.bodyLarge, localized = companyName == null)
                }
                JobDetailRow(label = "حالة الطلب") {
                    AppDropdownMenu(
                        items = JobStatus.entries,
                        selectedItem = job.status,
                        itemLabel = { it.label() },
                        onItemSelected = onStatusSelected,
                        enabled = enabled,
                    )
                }
                job.location?.let { location ->
                    JobDetailRow(label = "الموقع") {
                        Text(text = location, style = MaterialTheme.typography.bodyLarge, localized = false)
                    }
                }
                job.postingUrl?.let { url ->
                    JobDetailRow(label = "رابط الإعلان") {
                        Text(text = url, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, localized = false)
                    }
                }
                JobDetailRow(label = "تاريخ التقديم") {
                    job.appliedAt?.let { appliedAt ->
                        HijriDateText(
                            timestamp = appliedAt,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    } ?: Text("لم يُسجّل بعد", style = MaterialTheme.typography.bodyLarge)
                }
                JobDetailRow(label = "موعد المتابعة") {
                    job.followUpAt?.let { followUpAt ->
                        HijriDateText(
                            timestamp = followUpAt,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    } ?: Text("لم يُحدّد موعد متابعة", style = MaterialTheme.typography.bodyLarge)
                }
                JobDetailRow(label = "تاريخ الإضافة") {
                    HijriDateText(
                        timestamp = job.createdAt,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                JobDetailRow(label = "آخر تحديث") {
                    HijriDateText(
                        timestamp = job.updatedAt,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppButton(
                        text = "تعديل الفرصة",
                        onClick = onEdit,
                        leadingIcon = Icons.Filled.Edit,
                        enabled = enabled,
                    )
                    AppButton(
                        text = "حذف الفرصة",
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
private fun JobDetailRow(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Composable
private fun JobFormDialog(
    job: Job?,
    companyName: String,
    saving: Boolean,
    operationError: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, JobStatus, String, String, Long?, Long?) -> Unit,
) {
    var title by remember(job?.id) { mutableStateOf(job?.title.orEmpty()) }
    var company by remember(job?.id) { mutableStateOf(companyName) }
    var description by remember(job?.id) { mutableStateOf(job?.description.orEmpty()) }
    var status by remember(job?.id) { mutableStateOf(job?.status ?: JobStatus.SAVED) }
    var location by remember(job?.id) { mutableStateOf(job?.location.orEmpty()) }
    var postingUrl by remember(job?.id) { mutableStateOf(job?.postingUrl.orEmpty()) }
    var appliedAt by remember(job?.id) { mutableStateOf(job?.appliedAt) }
    var followUpAt by remember(job?.id) { mutableStateOf(job?.followUpAt) }
    var validationError by remember(job?.id) { mutableStateOf<String?>(null) }
    val followUpBeforeApplication = followUpAt?.let { followUp ->
        appliedAt?.let { applied -> followUp < applied }
    } == true
    val titleError = if (validationError != null) when {
        title.isBlank() -> "يرجى إدخال المسمى الوظيفي."
        title.trim().length > 200 -> "يجب ألا يتجاوز المسمى الوظيفي ٢٠٠ حرف."
        else -> null
    } else null
    val companyError = if (validationError != null && company.trim().length > 200) {
        "يجب ألا يتجاوز اسم الشركة ٢٠٠ حرف."
    } else null
    val descriptionError = if (validationError != null && description.length > 10000) {
        "يجب ألا يتجاوز الوصف ١٠٠٠٠ حرف."
    } else null
    val locationError = if (validationError != null && location.trim().length > 200) {
        "يجب ألا يتجاوز الموقع ٢٠٠ حرف."
    } else null
    val postingUrlError = if (validationError != null && postingUrl.trim().length > 2048) {
        "رابط الإعلان طويل جدًا."
    } else null
    val followUpError = if (validationError != null && followUpBeforeApplication) {
        "يجب أن يكون موعد المتابعة في تاريخ التقديم أو بعده."
    } else null

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (job == null) "إضافة فرصة مهنية" else "تعديل الفرصة المهنية") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                operationError?.let { AppFeedbackMessage(message = it, isError = true) }
                AppTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    label = "المسمى الوظيفي",
                    placeholder = "مثال: مصمم منتجات",
                    errorMessage = titleError,
                    enabled = !saving,
                )
                AppTextField(
                    value = company,
                    onValueChange = { company = it; validationError = null },
                    label = "الشركة",
                    placeholder = "أدخل اسم الشركة",
                    supportingText = "ستُضاف الشركة تلقائيًا إذا لم تكن مسجلة من قبل.",
                    errorMessage = companyError,
                    enabled = !saving,
                )
                AppTextField(
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    label = "الوصف",
                    placeholder = "تفاصيل الدور ومتطلباته",
                    errorMessage = descriptionError,
                    singleLine = false,
                    enabled = !saving,
                )
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "حالة الطلب", style = MaterialTheme.typography.labelLarge)
                    AppDropdownMenu(
                        items = JobStatus.entries,
                        selectedItem = status,
                        itemLabel = { it.label() },
                        onItemSelected = { status = it },
                        enabled = !saving,
                    )
                }
                AppTextField(
                    value = location,
                    onValueChange = { location = it; validationError = null },
                    label = "الموقع",
                    placeholder = "مدينة أو عمل عن بُعد",
                    errorMessage = locationError,
                    enabled = !saving,
                )
                AppTextField(
                    value = postingUrl,
                    onValueChange = { postingUrl = it; validationError = null },
                    label = "رابط الإعلان",
                    placeholder = "https://",
                    errorMessage = postingUrlError,
                    enabled = !saving,
                )
                HijriDateField(
                    timestamp = appliedAt,
                    label = "تاريخ التقديم",
                    placeholder = "اختر التاريخ الهجري",
                    supportingText = "اختر التاريخ الهجري أو اتركه فارغًا إن لم تتقدم بعد.",
                    enabled = !saving,
                    onDateChange = { appliedAt = it; validationError = null },
                )
                HijriDateField(
                    timestamp = followUpAt,
                    label = "موعد المتابعة",
                    placeholder = "اختر التاريخ الهجري",
                    supportingText = "موعد اختياري هجري للتواصل أو متابعة الطلب.",
                    errorMessage = followUpError,
                    enabled = !saving,
                    onDateChange = { followUpAt = it; validationError = null },
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    validationError = when {
                        title.isBlank() -> "يرجى إدخال المسمى الوظيفي."
                        title.trim().length > 200 -> "يجب ألا يتجاوز المسمى الوظيفي ٢٠٠ حرف."
                        company.trim().length > 200 -> "يجب ألا يتجاوز اسم الشركة ٢٠٠ حرف."
                        description.length > 10000 -> "يجب ألا يتجاوز الوصف ١٠٠٠٠ حرف."
                        location.trim().length > 200 -> "يجب ألا يتجاوز الموقع ٢٠٠ حرف."
                        postingUrl.trim().length > 2048 -> "رابط الإعلان طويل جدًا."
                        followUpBeforeApplication -> {
                            "يجب أن يكون موعد المتابعة في تاريخ التقديم أو بعده."
                        }

                        else -> null
                    }
                    if (validationError == null) {
                        onSave(title, company, description, status, location, postingUrl, appliedAt, followUpAt)
                    }
                },
            ) {
                Text(if (saving) "جارٍ الحفظ…" else "حفظ الفرصة")
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) {
                Text("إلغاء")
            }
        },
    )
}

private const val ALL_JOB_STATUSES = "جميع الحالات"
private const val ALL_JOB_COMPANIES = "جميع الشركات"