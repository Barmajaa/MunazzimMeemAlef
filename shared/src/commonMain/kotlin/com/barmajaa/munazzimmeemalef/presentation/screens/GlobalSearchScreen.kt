package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.AppErrorState
import com.barmajaa.munazzimmeemalef.presentation.components.AppLoadingState
import com.barmajaa.munazzimmeemalef.presentation.components.AppSearchBar
import com.barmajaa.munazzimmeemalef.presentation.components.AppTabs
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import kotlinx.coroutines.launch

@Composable
internal fun GlobalSearchScreen(
    taskRepository: TaskRepository,
    ideaRepository: IdeaRepository,
    jobRepository: JobRepository,
    companyRepository: CompanyRepository,
    onNavigate: (AppRoute) -> Unit,
) {
    var results by remember { mutableStateOf(emptyList<GlobalSearchResult>()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(SearchResultType.All) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun loadResults() {
        scope.launch {
            isLoading = true
            loadError = null
            try {
                val companies = companyRepository.getAll()
                val companyNames = companies.associate { it.id to it.name }
                results = buildList {
                    taskRepository.getAll().forEach { task ->
                        add(task.toSearchResult(task.companyId?.let(companyNames::get)))
                    }
                    ideaRepository.getAll().forEach { idea ->
                        add(idea.toSearchResult())
                    }
                    jobRepository.getAll().forEach { job ->
                        add(job.toSearchResult(job.companyId?.let(companyNames::get)))
                    }
                    companies.forEach { company ->
                        add(company.toSearchResult())
                    }
                }.sortedWith(compareByDescending<GlobalSearchResult> { it.updatedAt }.thenBy { it.title.lowercase() })
            } catch (exception: Exception) {
                loadError = "تعذّر تحميل نتائج البحث. يُرجى المحاولة مجددًا."
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(taskRepository, ideaRepository, jobRepository, companyRepository) {
        loadResults()
    }

    val visibleResults = remember(results, searchQuery, selectedType) {
        filterGlobalSearchResults(results, searchQuery, selectedType)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xl),
    ) {
        PageHeader(
            title = "البحث العام",
            description = "ابحث في المهام والأفكار والفرص المهنية والشركات من مكان واحد.",
        )

        AppSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSearch = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = "ابحث بالعنوان أو الوصف أو التصنيف أو الحالة",
        )

        AppTabs(
            tabs = SearchResultType.entries.map(SearchResultType::label),
            selectedIndex = SearchResultType.entries.indexOf(selectedType),
            onTabSelected = { index -> selectedType = SearchResultType.entries[index] },
        )

        if (isLoading) {
            AppLoadingState(message = "جارٍ تحميل المحتوى للبحث…")
        } else if (loadError != null && results.isEmpty()) {
            AppErrorState(
                title = "تعذّر تحميل نتائج البحث",
                description = loadError.orEmpty(),
                actionLabel = "إعادة المحاولة",
                onAction = ::loadResults,
            )
        } else if (visibleResults.isEmpty()) {
            EmptyState(
                icon = AppRoute.Search.icon,
                title = if (results.isEmpty()) "لا توجد بيانات للبحث عنها" else "لا توجد نتائج مطابقة",
                description = if (results.isEmpty()) {
                    "ستظهر هنا مهامك وأفكارك وفرصك المهنية وشركاتك."
                } else {
                    "جرّب كلمات أخرى أو اختر نوعًا مختلفًا من النتائج."
                },
            )
        } else {
            loadError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
            Text(
                text = "${visibleResults.size} نتيجة",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                visibleResults.forEach { result ->
                    SearchResultCard(result = result, onNavigate = onNavigate)
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    result: GlobalSearchResult,
    onNavigate: (AppRoute) -> Unit,
) {
    AppCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text(
                text = result.type.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = result.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (result.subtitle.isNotBlank()) {
                Text(
                    text = result.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { onNavigate(result.route) }) {
                    Text(text = "فتح في ${result.route.title}")
                }
            }
        }
    }
}

private fun Task.toSearchResult(companyName: String?): GlobalSearchResult = GlobalSearchResult(
    id = id,
    type = SearchResultType.Task,
    title = title,
    subtitle = description?.takeIf(String::isNotBlank)
        ?: listOfNotNull(category, status.searchLabel(), priority.searchLabel()).joinToString(" · "),
    searchableText = searchableText(title, description, category, companyName, status.searchLabel(), priority.searchLabel()),
    route = AppRoute.Tasks,
    updatedAt = updatedAt,
)

private fun Idea.toSearchResult(): GlobalSearchResult = GlobalSearchResult(
    id = id,
    type = SearchResultType.Idea,
    title = title,
    subtitle = description?.takeIf(String::isNotBlank) ?: listOfNotNull(category, status.searchLabel()).joinToString(" · "),
    searchableText = searchableText(title, description, category, status.searchLabel()),
    route = AppRoute.Ideas,
    updatedAt = updatedAt,
)

private fun Job.toSearchResult(companyName: String?): GlobalSearchResult = GlobalSearchResult(
    id = id,
    type = SearchResultType.Job,
    title = title,
    subtitle = listOfNotNull(companyName, location, status.searchLabel()).joinToString(" · "),
    searchableText = searchableText(title, description, companyName, location, postingUrl, status.searchLabel()),
    route = AppRoute.Jobs,
    updatedAt = updatedAt,
)

private fun Company.toSearchResult(): GlobalSearchResult = GlobalSearchResult(
    id = id,
    type = SearchResultType.Company,
    title = name,
    subtitle = listOfNotNull(industry, website).joinToString(" · "),
    searchableText = searchableText(name, website, industry, notes),
    route = AppRoute.Jobs,
    updatedAt = updatedAt,
)

private fun searchableText(vararg values: String?): String = values.filterNotNull().joinToString(" ")

private fun TaskStatus.searchLabel(): String = when (this) {
    TaskStatus.TODO -> "قيد الانتظار"
    TaskStatus.IN_PROGRESS -> "قيد التنفيذ"
    TaskStatus.DONE -> "مكتملة"
    TaskStatus.CANCELLED -> "ملغاة"
}

private fun TaskPriority.searchLabel(): String = when (this) {
    TaskPriority.LOW -> "منخفضة"
    TaskPriority.MEDIUM -> "متوسطة"
    TaskPriority.HIGH -> "عالية"
    TaskPriority.URGENT -> "عاجلة"
}

private fun IdeaStatus.searchLabel(): String = when (this) {
    IdeaStatus.CAPTURED -> "مدوّنة"
    IdeaStatus.EXPLORING -> "قيد الاستكشاف"
    IdeaStatus.ACTIONABLE -> "قابلة للتنفيذ"
    IdeaStatus.ARCHIVED -> "مؤرشفة"
}

private fun JobStatus.searchLabel(): String = when (this) {
    JobStatus.SAVED -> "محفوظة"
    JobStatus.APPLIED -> "تم التقديم"
    JobStatus.INTERVIEWING -> "مقابلة"
    JobStatus.OFFER -> "عرض وظيفي"
    JobStatus.REJECTED -> "مرفوضة"
    JobStatus.WITHDRAWN -> "منسحبة"
}