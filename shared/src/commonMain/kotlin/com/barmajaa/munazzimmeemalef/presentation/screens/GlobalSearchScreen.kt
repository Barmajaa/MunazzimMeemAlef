package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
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
import com.barmajaa.munazzimmeemalef.application.service.SearchService
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.domain.usecase.CompanySearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.IdeaSearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.JobSearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.TaskSearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.TaskSortOrder as DomainTaskSortOrder
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.AppErrorState
import com.barmajaa.munazzimmeemalef.presentation.components.AppLoadingState
import com.barmajaa.munazzimmeemalef.presentation.components.AppSearchBar
import com.barmajaa.munazzimmeemalef.presentation.components.AppTabs
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.rethrowIfCancellation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun GlobalSearchScreen(
    searchService: SearchService,
    onNavigate: (AppRoute) -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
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
                val companies = searchService.companies(CompanySearchCriteria())
                val tasks = searchService.tasks(TaskSearchCriteria(sortBy = DomainTaskSortOrder.RecentlyUpdated))
                val ideas = searchService.ideas(IdeaSearchCriteria())
                val jobs = searchService.jobs(JobSearchCriteria())
                results = withContext(Dispatchers.Default) {
                    buildGlobalSearchResults(companies, tasks, ideas, jobs, isEnglish)
                }
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
                loadError = "تعذّر تحميل نتائج البحث. يُرجى المحاولة مجددًا."
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(searchService, isEnglish) {
        loadResults()
    }

    val visibleResults = remember(results, searchQuery, selectedType) {
        filterGlobalSearchResults(results, searchQuery, selectedType)
    }
    var displayedPage by remember(searchQuery, selectedType) { mutableStateOf(0) }
    val displayedResults = remember(visibleResults, displayedPage) {
        globalSearchResultsToDisplay(visibleResults, displayedPage)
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
            GlobalSearchResultList(
                visibleResults = visibleResults,
                displayedResults = displayedResults,
                isEnglish = isEnglish,
                onNavigate = onNavigate,
                onShowMore = { displayedPage++ },
            )
        }
    }
}

internal fun buildGlobalSearchResults(
    companies: List<Company>,
    tasks: List<Task>,
    ideas: List<Idea>,
    jobs: List<Job>,
    isEnglish: Boolean,
): List<GlobalSearchResult> {
    val companyNames = companies.associate { it.id to it.name }
    return buildList {
        tasks.forEach { task ->
            add(task.toSearchResult(task.companyId?.let(companyNames::get), isEnglish))
        }
        ideas.forEach { idea ->
            add(idea.toSearchResult(isEnglish))
        }
        jobs.forEach { job ->
            add(job.toSearchResult(job.companyId?.let(companyNames::get), isEnglish))
        }
        companies.forEach { company ->
            add(company.toSearchResult())
        }
    }.sortedWith(compareByDescending<GlobalSearchResult> { it.updatedAt }.thenBy { it.title.lowercase() })
}

@Composable
internal fun GlobalSearchResultList(
    visibleResults: List<GlobalSearchResult>,
    displayedResults: List<GlobalSearchResult>,
    isEnglish: Boolean,
    onNavigate: (AppRoute) -> Unit,
    onShowMore: () -> Unit,
) {
    Text(
        text = "${visibleResults.size} نتيجة",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        displayedResults.forEach { result ->
            SearchResultCard(result = result, isEnglish = isEnglish, onNavigate = onNavigate)
        }
    }
    if (displayedResults.size < visibleResults.size) {
        TextButton(onClick = onShowMore) {
            Text(text = "عرض المزيد (${visibleResults.size - displayedResults.size})")
        }
    }
}

@Composable
private fun SearchResultCard(
    result: GlobalSearchResult,
    isEnglish: Boolean,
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
                localized = false,
            )
            if (result.subtitle.isNotBlank()) {
                Text(
                    text = result.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    localized = false,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { onNavigate(result.route) }) {
                    Text(
                        text = "${if (isEnglish) "Open in" else "فتح في"} ${result.route.displayTitle(isEnglish)}",
                        localized = false,
                    )
                }
            }
        }
    }
}

private fun Task.toSearchResult(companyName: String?, isEnglish: Boolean): GlobalSearchResult = GlobalSearchResult(
    id = id,
    type = SearchResultType.Task,
    title = title,
    subtitle = description?.takeIf(String::isNotBlank)
        ?: listOfNotNull(category, status.searchLabel(isEnglish), priority.searchLabel(isEnglish)).joinToString(" · "),
    searchableText = searchableText(title, description, category, companyName, status.searchLabel(isEnglish), priority.searchLabel(isEnglish)),
    route = AppRoute.Tasks,
    updatedAt = updatedAt,
)

private fun Idea.toSearchResult(isEnglish: Boolean): GlobalSearchResult = GlobalSearchResult(
    id = id,
    type = SearchResultType.Idea,
    title = title,
    subtitle = description?.takeIf(String::isNotBlank) ?: listOfNotNull(category, status.searchLabel(isEnglish)).joinToString(" · "),
    searchableText = searchableText(title, description, category, status.searchLabel(isEnglish)),
    route = AppRoute.Ideas,
    updatedAt = updatedAt,
)

private fun Job.toSearchResult(companyName: String?, isEnglish: Boolean): GlobalSearchResult = GlobalSearchResult(
    id = id,
    type = SearchResultType.Job,
    title = title,
    subtitle = listOfNotNull(companyName, location, status.searchLabel(isEnglish)).joinToString(" · "),
    searchableText = searchableText(title, description, companyName, location, postingUrl, status.searchLabel(isEnglish)),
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

private fun TaskStatus.searchLabel(isEnglish: Boolean): String = when (this) {
    TaskStatus.TODO -> if (isEnglish) "To do" else "قيد الانتظار"
    TaskStatus.IN_PROGRESS -> if (isEnglish) "In progress" else "قيد التنفيذ"
    TaskStatus.DONE -> if (isEnglish) "Completed" else "مكتملة"
    TaskStatus.CANCELLED -> if (isEnglish) "Cancelled" else "ملغاة"
}

private fun TaskPriority.searchLabel(isEnglish: Boolean): String = when (this) {
    TaskPriority.LOW -> if (isEnglish) "Low" else "منخفضة"
    TaskPriority.MEDIUM -> if (isEnglish) "Medium" else "متوسطة"
    TaskPriority.HIGH -> if (isEnglish) "High" else "عالية"
    TaskPriority.URGENT -> if (isEnglish) "Urgent" else "عاجلة"
}

private fun IdeaStatus.searchLabel(isEnglish: Boolean): String = when (this) {
    IdeaStatus.CAPTURED -> if (isEnglish) "Captured" else "مدوّنة"
    IdeaStatus.EXPLORING -> if (isEnglish) "Exploring" else "قيد الاستكشاف"
    IdeaStatus.ACTIONABLE -> if (isEnglish) "Actionable" else "قابلة للتنفيذ"
    IdeaStatus.ARCHIVED -> if (isEnglish) "Archived" else "مؤرشفة"
}

private fun JobStatus.searchLabel(isEnglish: Boolean): String = when (this) {
    JobStatus.SAVED -> if (isEnglish) "Saved" else "محفوظة"
    JobStatus.APPLIED -> if (isEnglish) "Applied" else "تم التقديم"
    JobStatus.INTERVIEWING -> if (isEnglish) "Interviewing" else "مقابلة"
    JobStatus.OFFER -> if (isEnglish) "Offer" else "عرض وظيفي"
    JobStatus.REJECTED -> if (isEnglish) "Rejected" else "مرفوضة"
    JobStatus.WITHDRAWN -> if (isEnglish) "Withdrawn" else "منسحبة"
}