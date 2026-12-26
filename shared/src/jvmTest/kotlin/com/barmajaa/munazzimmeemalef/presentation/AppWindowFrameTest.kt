package com.barmajaa.munazzimmeemalef.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTaskProjectRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTimeEntryRepository
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.model.AppSettingKey
import com.barmajaa.munazzimmeemalef.presentation.components.AppWindowChromeState
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode
import java.util.Properties
import kotlinx.coroutines.runBlocking
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Rule
import org.junit.Test

class AppWindowFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var databaseManager: DatabaseManager? = null

    @After
    fun tearDown() {
        databaseManager?.close()
    }

    @Test
    fun titleBarShowsAppNameActiveRouteAndMirrorsControlsInRtlAndLtr() {
        val arabicServices = createServices(AppLanguage.Arabic, AppThemeMode.Light)
        composeRule.setContent {
            var route by remember { mutableStateOf(AppRoute.Home) }
            Box(Modifier.requiredSize(1_000.dp, 700.dp)) {
                App(
                    services = arabicServices,
                    selectedRoute = route,
                    onRouteSelected = { route = it },
                    onLanguageChanged = {},
                    windowChrome = AppWindowChromeState(
                        isMaximized = false,
                        onMinimize = {},
                        onToggleMaximize = {},
                        onClose = {},
                    ),
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("منظّم ميم ألف").assertIsDisplayed()
        composeRule.onAllNodesWithText(AppRoute.Tasks.title)[0].performClick()
        composeRule.waitForIdle()

        val titleBounds = composeRule.onNodeWithText("منظّم ميم ألف").getUnclippedBoundsInRoot()
        val closeBounds = composeRule.onNodeWithContentDescription("إغلاق النافذة").getUnclippedBoundsInRoot()
        val minimizeBounds = composeRule.onNodeWithContentDescription("تصغير النافذة").getUnclippedBoundsInRoot()
        // Arabic RTL: title on the right, window controls on the left with Close at the outermost left edge
        assertTrue(titleBounds.left > closeBounds.right)
        assertTrue(closeBounds.left < minimizeBounds.left)
    }

    @Test
    fun englishLtrPlacesTitleOnLeftAndCloseAtOutermostRight() {
        val englishServices = createServices(AppLanguage.English, AppThemeMode.Dark)
        composeRule.setContent {
            var route by remember { mutableStateOf(AppRoute.Home) }
            Box(Modifier.requiredSize(1_000.dp, 700.dp)) {
                App(
                    services = englishServices,
                    selectedRoute = route,
                    onRouteSelected = { route = it },
                    onLanguageChanged = {},
                    windowChrome = AppWindowChromeState(
                        isMaximized = true,
                        isActive = false,
                        onMinimize = {},
                        onToggleMaximize = {},
                        onClose = {},
                    ),
                )
            }
        }
        composeRule.waitForIdle()

        val titleBounds = composeRule.onNodeWithText("Munazzim Meem Alef").getUnclippedBoundsInRoot()
        val closeBounds = composeRule.onNodeWithContentDescription("Close window").getUnclippedBoundsInRoot()
        val restoreBounds = composeRule.onNodeWithContentDescription("Restore window").getUnclippedBoundsInRoot()
        val minimizeBounds = composeRule.onNodeWithContentDescription("Minimize window").getUnclippedBoundsInRoot()
        // English LTR: title on the left, controls on the right with Close at the outermost right edge
        assertTrue(titleBounds.right < minimizeBounds.left)
        assertTrue(minimizeBounds.left < restoreBounds.left)
        assertTrue(restoreBounds.left < closeBounds.left)
    }

    @Test
    fun windowControlButtonsInvokeTheirCallbacksAndReflectMaximizeState() {
        val services = createServices(AppLanguage.Arabic, AppThemeMode.Light)
        var minimized = 0
        var toggledMaximize = 0
        var closed = 0

        composeRule.setContent {
            var isMaximized by remember { mutableStateOf(false) }
            Box(Modifier.requiredSize(1_000.dp, 700.dp)) {
                App(
                    services = services,
                    selectedRoute = AppRoute.Home,
                    onRouteSelected = {},
                    onLanguageChanged = {},
                    windowChrome = AppWindowChromeState(
                        isMaximized = isMaximized,
                        onMinimize = { minimized += 1 },
                        onToggleMaximize = {
                            toggledMaximize += 1
                            isMaximized = !isMaximized
                        },
                        onClose = { closed += 1 },
                    ),
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription("تصغير النافذة").performClick()
        composeRule.onNodeWithContentDescription("تكبير النافذة").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("استعادة النافذة").assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription("إغلاق النافذة").performClick()

        assertEquals(1, minimized)
        assertEquals(2, toggledMaximize)
        assertEquals(1, closed)
    }

    private fun createServices(language: AppLanguage, themeMode: AppThemeMode): ApplicationServices {
        databaseManager?.close()
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val manager = DatabaseManager(driver)
        databaseManager = manager
        val db = manager.database
        return ApplicationServices(
            taskRepository = SqlDelightTaskRepository(db),
            taskProjectRepository = SqlDelightTaskProjectRepository(db),
            ideaRepository = SqlDelightIdeaRepository(db),
            jobRepository = SqlDelightJobRepository(db),
            companyRepository = SqlDelightCompanyRepository(db),
            timeEntryRepository = SqlDelightTimeEntryRepository(db),
            notificationRepository = SqlDelightNotificationRepository(db),
            settingsRepository = SqlDelightSettingsRepository(db),
            applicationDataRepository = SqlDelightApplicationDataRepository(db),
        ).also { services ->
            runBlocking {
                services.settings.save(AppSetting(AppSettingKey.Language, language.localeTag, updatedAt = 1))
                services.settings.save(AppSetting(AppSettingKey.ThemeMode, themeMode.name, updatedAt = 1))
            }
        }
    }
}
