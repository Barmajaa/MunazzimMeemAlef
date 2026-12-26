package com.barmajaa.munazzimmeemalef.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.application.ApplicationServices
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightApplicationDataRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightCompanyRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightIdeaRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightJobRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightNotificationRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightSettingsRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTaskRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTimeEntryRepository
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.model.AppSettingKey
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import java.util.Properties
import kotlinx.coroutines.runBlocking
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Rule
import org.junit.Test

class AppUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var fixture: TestFixture? = null

    @After
    fun closeDatabase() {
        fixture?.databaseManager?.close()
    }

    @Test
    fun navigationVisitsEveryApplicationRoute() {
        val services = createFixture().services
        setApplicationContent(services)

        AppRoute.entries.forEach { route ->
            composeRule.onAllNodesWithText(route.title)[0].performClick()
            composeRule.waitForIdle()
            val pageTitleMatcher = hasText(route.screenTitle()) and isHeading()
            val pageTitles = composeRule.onAllNodes(pageTitleMatcher)
            assertTrue(pageTitles.fetchSemanticsNodes().isNotEmpty())
            pageTitles[pageTitles.fetchSemanticsNodes().lastIndex].assertIsDisplayed()
        }
    }

    @Test
    fun freshProfileUsesArabicHomeAndSystemThemeDefaults() {
        val services = createFixture().services
        assertTrue(runBlocking { services.settings.getAll().isEmpty() })
        setApplicationContent(services)

        composeRule.onNodeWithText("مرحبًا بك").assertIsDisplayed()
        composeRule.onNodeWithText("مساحة عمل شخصية").assertIsDisplayed()
        composeRule.onAllNodesWithText("الإعدادات")[0].performClick()
        composeRule.onNodeWithText("العربية").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("المظهر حسب النظام").assertIsSelected()
        composeRule.onNodeWithContentDescription("كانبان").assertIsDisplayed()
    }

    @Test
    fun taskFormValidatesRequiredTitleAndSavesValidInput() {
        val services = createFixture().services
        setApplicationContent(services)
        openTasks()

        composeRule.onAllNodesWithText("إضافة مهمة")[0].performClick()
        composeRule.onNodeWithText("حفظ المهمة").performClick()
        composeRule.onNodeWithText("يرجى إدخال عنوان للمهمة.").assertIsDisplayed()

        composeRule.onAllNodes(hasSetTextAction())[1].performTextInput("اختبار إدخال المهمة")
        composeRule.onNodeWithText("حفظ المهمة").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("اختبار إدخال المهمة").assertIsDisplayed()
        composeRule.onNodeWithText("تمت إضافة المهمة.").assertIsDisplayed()
    }

    @Test
    fun deleteDialogCanBeDismissedWithoutDeletingTheTask() {
        val services = createFixture().services
        seedTask(services, Task(id = "keep-task", title = "مهمة للاحتفاظ", createdAt = 1, updatedAt = 1))
        setApplicationContent(services)
        openTasks()

        composeRule.onNodeWithContentDescription("خيارات المهمة: مهمة للاحتفاظ").performClick()
        composeRule.onNodeWithText("حذف المهمة").performClick()
        composeRule.onNodeWithText("هل تريد حذف المهمة؟").assertIsDisplayed()
        composeRule.onNodeWithText("الاحتفاظ بالمهمة").performClick()

        assertTrue(composeRule.onAllNodesWithText("هل تريد حذف المهمة؟").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("مهمة للاحتفاظ").assertIsDisplayed()
    }

    @Test
    fun taskSearchAndStatusFilterNarrowVisibleResults() {
        val services = createFixture().services
        seedTask(
            services,
            Task(
                id = "alpha-task",
                title = "Alpha planning",
                description = "Unique needle",
                category = "Planning",
                createdAt = 1,
                updatedAt = 1,
            ),
        )
        seedTask(
            services,
            Task(
                id = "beta-task",
                title = "Beta review",
                status = TaskStatus.IN_PROGRESS,
                category = "Review",
                createdAt = 2,
                updatedAt = 2,
            ),
        )
        setApplicationContent(services)
        openTasks()

        composeRule.onNode(hasSetTextAction()).performTextInput("needle")
        composeRule.onNodeWithText("Alpha planning").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Beta review").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithContentDescription("مسح البحث").performClick()
        composeRule.onNodeWithContentDescription("جميع الحالات").performClick()
        composeRule.onAllNodes(hasText("قيد التنفيذ") and hasClickAction())[1].performClick()

        composeRule.onNodeWithText("Beta review").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Alpha planning").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun themePreferenceUpdatesTheApplicationTheme() {
        val services = createFixture().services
        runBlocking {
            services.settings.save(AppSetting(AppSettingKey.ThemeMode, "Light", updatedAt = 1))
        }
        setApplicationContent(services)

        composeRule.onAllNodesWithText("الإعدادات")[0].performClick()
        composeRule.onNodeWithContentDescription("المظهر داكن")
            .performScrollTo()
            .assertIsNotSelected()
            .performClick()
        composeRule.onNodeWithContentDescription("المظهر داكن").performScrollTo().assertIsSelected()
        composeRule.onNodeWithContentDescription("التبديل إلى المظهر الفاتح").assertIsDisplayed()
    }

    @Test
    fun taskManagementMethodologyCanBeSelectedAndSaved() {
        val services = createFixture().services
        setApplicationContent(services)
        composeRule.onAllNodesWithText("الإعدادات")[0].performClick()

        composeRule.onNodeWithText("إدارة المهام").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("كانبان").performClick()
        composeRule.onNodeWithText("مصفوفة أيزنهاور").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking {
                services.settings.findByKey(AppSettingKey.TaskManagementMethodology)?.value ==
                    TaskManagementMethodology.EISENHOWER_MATRIX.name
            }
        }
        composeRule.onNodeWithContentDescription("مصفوفة أيزنهاور").assertIsDisplayed()
    }

    @Test
    fun taskManagementMethodologyLoadsFromSavedSettings() {
        val services = createFixture().services
        runBlocking {
            services.settings.save(
                AppSetting(
                    AppSettingKey.TaskManagementMethodology,
                    TaskManagementMethodology.MOSCOW.name,
                    updatedAt = 1,
                ),
            )
        }
        setApplicationContent(services)
        composeRule.onAllNodesWithText("الإعدادات")[0].performClick()
        composeRule.onNodeWithContentDescription("منهجية MoSCoW").assertIsDisplayed()
    }

    @Test
    fun compactWindowCollapsesTheSidebarWithoutHidingNavigation() {
        val services = createFixture().services
        var width by mutableStateOf(950.dp)
        setApplicationContent(services, width = { width })

        composeRule.onNodeWithText("مساحة عمل شخصية").assertIsDisplayed()
        width = 700.dp
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("مساحة عمل شخصية").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithContentDescription("المهام").assertIsDisplayed()
    }

    @Test
    fun controlNOpensTheNewTaskDialogFromTheTasksScreen() {
        val services = createFixture().services
        setApplicationContent(services)
        openTasks()

        composeRule.onRoot().performKeyInput {
            withKeyDown(Key.CtrlLeft) {
                pressKey(Key.N)
            }
        }

        composeRule.onNodeWithText("حفظ المهمة").assertIsDisplayed()
    }

    private fun createFixture(): TestFixture {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        val database = databaseManager.database
        return TestFixture(
            databaseManager = databaseManager,
            services = ApplicationServices(
                taskRepository = SqlDelightTaskRepository(database),
                ideaRepository = SqlDelightIdeaRepository(database),
                jobRepository = SqlDelightJobRepository(database),
                companyRepository = SqlDelightCompanyRepository(database),
                timeEntryRepository = SqlDelightTimeEntryRepository(database),
                notificationRepository = SqlDelightNotificationRepository(database),
                settingsRepository = SqlDelightSettingsRepository(database),
                applicationDataRepository = SqlDelightApplicationDataRepository(database),
            ),
        ).also { fixture = it }
    }

    private fun setApplicationContent(
        services: ApplicationServices,
        width: () -> Dp = { 1_000.dp },
    ) {
        composeRule.setContent {
            var selectedRoute by remember { mutableStateOf(AppRoute.Home) }
            Box(Modifier.requiredSize(width(), 700.dp)) {
                App(
                    services = services,
                    selectedRoute = selectedRoute,
                    onRouteSelected = { selectedRoute = it },
                    onLanguageChanged = {},
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun openTasks() {
        composeRule.onAllNodesWithText(AppRoute.Tasks.title)[0].performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("مهامك").assertIsDisplayed()
    }

    private fun seedTask(services: ApplicationServices, task: Task) {
        runBlocking { services.tasks.create(task) }
    }

    private fun AppRoute.screenTitle(): String = when (this) {
        AppRoute.Home -> "مرحبًا بك"
        AppRoute.Search -> "البحث العام"
        AppRoute.Tasks -> "مهامك"
        AppRoute.Ideas -> "أفكارك"
        AppRoute.Jobs -> "فرصك المهنية"
        AppRoute.Calendar -> "التقويم الهجري"
        AppRoute.TimeManagement -> "إدارة الوقت"
        AppRoute.Notifications -> "الإشعارات"
        AppRoute.Settings -> "الإعدادات"
    }

    private data class TestFixture(
        val databaseManager: DatabaseManager,
        val services: ApplicationServices,
    )
}