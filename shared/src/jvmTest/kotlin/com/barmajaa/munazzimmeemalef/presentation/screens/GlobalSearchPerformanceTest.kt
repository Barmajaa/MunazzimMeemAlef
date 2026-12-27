package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.application.logging.ConsoleAppLogger
import com.barmajaa.munazzimmeemalef.application.service.SearchService
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightCompanyRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightIdeaRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightJobRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTaskRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CompanySearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.IdeaSearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.JobSearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.SearchAndFilterUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.TaskSearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.TaskSortOrder
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode
import com.barmajaa.munazzimmeemalef.presentation.theme.MunazzimTheme
import java.io.File
import java.util.Properties
import kotlin.math.ceil
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Rule
import org.junit.Test

class GlobalSearchPerformanceTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun profileLargeDatasetSearchAndFirstPageBudgets() {
        val databaseFile = File.createTempFile("global-search-profile-", ".db")
        val databaseUrl = "jdbc:sqlite:${databaseFile.absolutePath.replace('\\', '/')}"
        val properties = Properties().apply { setProperty("foreign_keys", "true") }
        try {
            DatabaseManager(
                JdbcSqliteDriver(url = databaseUrl, properties = properties, schema = AppDatabase.Schema),
            ).useDatabase { databaseManager ->
                seedLargeDataset(databaseManager.database)
            }

            val databaseManager = DatabaseManager(JdbcSqliteDriver(url = databaseUrl, properties = properties))
            try {
                val searchService = createSearchService(databaseManager.database)
                val profile = runBlocking {
                    val firstConnectionPass = measureSearch(searchService)
                    repeat(WARMUP_ITERATIONS) { measureSearch(searchService) }
                    val warm = List(MEASURED_ITERATIONS) { measureSearch(searchService) }
                    firstConnectionPass to warm
                }
                val (firstConnectionPass, warm) = profile
                assertEquals(TOTAL_RECORDS, firstConnectionPass.results.size)
                assertEquals(TOTAL_RECORDS, warm.last().results.size)

                val renderTimes = measureFirstPageRendering(warm.last().results)
                val loadTimes = warm.map { it.queryNanos + it.mappingNanos }
                val loadP95 = percentileMillis(loadTimes, 0.95)
                val renderP95 = percentileMillis(renderTimes, 0.95)
                println(
                    "GLOBAL_SEARCH_PROFILE " +
                        "records=$TOTAL_RECORDS pageSize=$GLOBAL_SEARCH_PAGE_SIZE " +
                        "os=${System.getProperty("os.name")} ${System.getProperty("os.arch")} " +
                        "java=${System.getProperty("java.version")} " +
                        "processors=${Runtime.getRuntime().availableProcessors()} " +
                        "firstConnectionQueryMs=${milliseconds(firstConnectionPass.queryNanos)} " +
                        "firstConnectionMappingMs=${milliseconds(firstConnectionPass.mappingNanos)} " +
                        "warmQueryP50Ms=${percentileMillis(warm.map { it.queryNanos }, 0.50)} " +
                        "warmQueryP95Ms=${percentileMillis(warm.map { it.queryNanos }, 0.95)} " +
                        "warmMappingP50Ms=${percentileMillis(warm.map { it.mappingNanos }, 0.50)} " +
                        "warmMappingP95Ms=${percentileMillis(warm.map { it.mappingNanos }, 0.95)} " +
                        "warmLoadP50Ms=${percentileMillis(loadTimes, 0.50)} " +
                        "warmLoadP95Ms=$loadP95 " +
                        "firstPageP50Ms=${percentileMillis(renderTimes, 0.50)} " +
                        "firstPageP95Ms=$renderP95",
                )

                assertTrue(
                    loadP95 <= LOAD_BUDGET_MS,
                    "Global-search load p95 was ${loadP95}ms (budget: ${LOAD_BUDGET_MS}ms)",
                )
                assertTrue(
                    renderP95 <= FIRST_PAGE_BUDGET_MS,
                    "Global-search first-page render p95 was ${renderP95}ms (budget: ${FIRST_PAGE_BUDGET_MS}ms)",
                )
            } finally {
                databaseManager.close()
            }
        } finally {
            databaseFile.delete()
        }
    }

    private fun seedLargeDataset(database: AppDatabase) {
        database.transaction {
            repeat(RECORDS_PER_TYPE) { index ->
                val timestamp = index.toLong() + 1
                database.appDatabaseQueries.insertCompany(
                    "company-$index",
                    "Profile company $index",
                    "https://company-$index.example",
                    if (index % 2 == 0) "Technology" else "Design",
                    "Representative company notes for record $index",
                    timestamp,
                    timestamp,
                )
            }
            repeat(RECORDS_PER_TYPE) { index ->
                val timestamp = index.toLong() + 1
                database.appDatabaseQueries.insertTask(
                    "task-$index",
                    "Profile task $index",
                    "Representative task description for record $index",
                    if (index % 2 == 0) "TODO" else "IN_PROGRESS",
                    TASK_PRIORITIES[index % TASK_PRIORITIES.size],
                    if (index % 2 == 0) "Work" else "Personal",
                    "company-$index",
                    null,
                    timestamp + 86_400_000,
                    timestamp,
                    timestamp,
                )
            }
            repeat(RECORDS_PER_TYPE) { index ->
                val timestamp = index.toLong() + 1
                database.appDatabaseQueries.insertIdea(
                    "idea-$index",
                    "Profile idea $index",
                    "Representative idea description for record $index",
                    IDEA_STATUSES[index % IDEA_STATUSES.size],
                    if (index % 2 == 0) "Product" else "Personal",
                    timestamp,
                    timestamp,
                )
            }
            repeat(RECORDS_PER_TYPE) { index ->
                val timestamp = index.toLong() + 1
                database.appDatabaseQueries.insertJob(
                    "job-$index",
                    "company-$index",
                    "Profile job $index",
                    "Representative job description for record $index",
                    JOB_STATUSES[index % JOB_STATUSES.size],
                    if (index % 2 == 0) "Remote" else "Hybrid",
                    "https://jobs.example/$index",
                    null,
                    timestamp + 86_400_000,
                    timestamp,
                    timestamp,
                )
            }
        }
    }

    private fun createSearchService(database: AppDatabase): SearchService = SearchService(
        search = SearchAndFilterUseCase(
            SqlDelightTaskRepository(database),
            SqlDelightIdeaRepository(database),
            SqlDelightJobRepository(database),
            SqlDelightCompanyRepository(database),
        ),
        errors = ApplicationErrorHandler(ConsoleAppLogger()),
    )

    private suspend fun measureSearch(searchService: SearchService): SearchMeasurement {
        val queryStart = System.nanoTime()
        val companies = searchService.companies(CompanySearchCriteria())
        val tasks = searchService.tasks(TaskSearchCriteria(sortBy = TaskSortOrder.RecentlyUpdated))
        val ideas = searchService.ideas(IdeaSearchCriteria())
        val jobs = searchService.jobs(JobSearchCriteria())
        val queryNanos = System.nanoTime() - queryStart

        val mappingStart = System.nanoTime()
        val results = withContext(Dispatchers.Default) {
            buildGlobalSearchResults(companies, tasks, ideas, jobs, isEnglish = true)
        }
        return SearchMeasurement(queryNanos, System.nanoTime() - mappingStart, results)
    }

    private fun measureFirstPageRendering(results: List<GlobalSearchResult>): List<Long> {
        val renderPass = mutableIntStateOf(0)
        composeRule.setContent {
            MunazzimTheme(themeMode = AppThemeMode.Light, language = AppLanguage.English) {
                Box(Modifier.requiredSize(1_000.dp, 700.dp)) {
                    key(renderPass.intValue) {
                        val visibleResults = filterProfileResults(results)
                        val displayedResults = globalSearchResultsToDisplay(visibleResults, pageIndex = 0)
                        GlobalSearchResultList(
                            visibleResults = visibleResults,
                            displayedResults = displayedResults,
                            isEnglish = true,
                            onNavigate = {},
                            onShowMore = {},
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val firstTitle = results.first().title
        composeRule.onNodeWithText(firstTitle).assertIsDisplayed()

        fun recomposePage() {
            composeRule.runOnUiThread { renderPass.intValue++ }
            composeRule.waitForIdle()
            composeRule.onNodeWithText(firstTitle).assertIsDisplayed()
        }

        repeat(WARMUP_ITERATIONS) { recomposePage() }
        return List(MEASURED_ITERATIONS) {
            val start = System.nanoTime()
            recomposePage()
            System.nanoTime() - start
        }
    }

    private fun filterProfileResults(results: List<GlobalSearchResult>): List<GlobalSearchResult> =
        filterGlobalSearchResults(results, query = "", type = SearchResultType.All)

    private fun percentileMillis(samples: List<Long>, percentile: Double): Double {
        val rank = ceil(samples.size * percentile).toInt().coerceIn(1, samples.size)
        return milliseconds(samples.sorted()[rank - 1])
    }

    private fun milliseconds(nanos: Long): Double = nanos / NANOS_PER_MILLISECOND

    private data class SearchMeasurement(
        val queryNanos: Long,
        val mappingNanos: Long,
        val results: List<GlobalSearchResult>,
    )

    private companion object {
        const val RECORDS_PER_TYPE = 1_000
        const val TOTAL_RECORDS = RECORDS_PER_TYPE * 4
        const val WARMUP_ITERATIONS = 5
        const val MEASURED_ITERATIONS = 30
        const val LOAD_BUDGET_MS = 1_000.0
        const val FIRST_PAGE_BUDGET_MS = 250.0
        const val NANOS_PER_MILLISECOND = 1_000_000.0
        val TASK_PRIORITIES = listOf("LOW", "MEDIUM", "HIGH", "URGENT")
        val IDEA_STATUSES = listOf("CAPTURED", "EXPLORING", "ACTIONABLE", "ARCHIVED")
        val JOB_STATUSES = listOf("SAVED", "APPLIED", "INTERVIEWING", "OFFER", "REJECTED", "WITHDRAWN")
    }
}

private inline fun DatabaseManager.useDatabase(block: (DatabaseManager) -> Unit) {
    try {
        block(this)
    } finally {
        close()
    }
}