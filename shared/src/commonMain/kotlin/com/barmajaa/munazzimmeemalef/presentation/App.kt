package com.barmajaa.munazzimmeemalef.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.model.AppSettingKey
import com.barmajaa.munazzimmeemalef.domain.repository.ApplicationDataRepository
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.NotificationRepository
import com.barmajaa.munazzimmeemalef.domain.repository.SettingsRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import com.barmajaa.munazzimmeemalef.presentation.components.AppTopBar
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.navigation.NavigationSidebar
import com.barmajaa.munazzimmeemalef.presentation.screens.AppScreen
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode
import com.barmajaa.munazzimmeemalef.presentation.theme.MunazzimTheme
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.platform.setPlatformLocale
import kotlinx.coroutines.launch

@Composable
fun App(
    taskRepository: TaskRepository,
    ideaRepository: IdeaRepository,
    jobRepository: JobRepository,
    companyRepository: CompanyRepository,
    timeEntryRepository: TimeEntryRepository,
    notificationRepository: NotificationRepository,
    settingsRepository: SettingsRepository,
    applicationDataRepository: ApplicationDataRepository,
    selectedRoute: AppRoute,
    onRouteSelected: (AppRoute) -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit,
) {
    var settings by remember { mutableStateOf(emptyMap<String, String>()) }
    var settingsLoaded by remember { mutableStateOf(false) }
    var settingsLoadFailed by remember { mutableStateOf(false) }
    var settingsSaveFailed by remember { mutableStateOf(false) }
    var isSidebarCollapsed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val themeMode = AppThemeMode.entries.firstOrNull { it.name == settings[AppSettingKey.ThemeMode] }
        ?: AppThemeMode.System
    val language = AppLanguage.fromCode(settings[AppSettingKey.Language])
    val isSystemDarkTheme = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.System -> isSystemDarkTheme
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }

    LaunchedEffect(settingsRepository) {
        try {
            settings = settingsRepository.getAll().associate { it.key to it.value }
            onRouteSelected(AppRoute.fromPath(settings[AppSettingKey.DefaultRoute].orEmpty()))
            isSidebarCollapsed = settings[AppSettingKey.SidebarCollapsed].toBoolean()
        } catch (exception: Exception) {
            settingsLoadFailed = true
        } finally {
            settingsLoaded = true
        }
    }

    LaunchedEffect(language) {
        setPlatformLocale(language.localeTag)
        onLanguageChanged(language)
    }

    fun updateSetting(key: String, value: String) {
        settings = settings + (key to value)
        if (key == AppSettingKey.SidebarCollapsed) isSidebarCollapsed = value.toBoolean()
        scope.launch {
            try {
                settingsRepository.save(AppSetting(key, value, currentTimeMillis()))
                settingsSaveFailed = false
            } catch (exception: Exception) {
                settingsSaveFailed = true
            }
        }
    }

    suspend fun reloadSettings() {
        settings = settingsRepository.getAll().associate { it.key to it.value }
        onRouteSelected(AppRoute.fromPath(settings[AppSettingKey.DefaultRoute].orEmpty()))
        isSidebarCollapsed = settings[AppSettingKey.SidebarCollapsed].toBoolean()
        settingsLoadFailed = false
        settingsSaveFailed = false
    }

    MunazzimTheme(themeMode = themeMode, language = language) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isCompactWindow = maxWidth < AppDimensions.sidebarCollapseBreakpoint
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationSidebar(
                        selectedRoute = selectedRoute,
                        isCollapsed = isSidebarCollapsed || isCompactWindow,
                        showCollapseToggle = !isCompactWindow,
                        onToggleCollapse = {
                            updateSetting(AppSettingKey.SidebarCollapsed, (!isSidebarCollapsed).toString())
                        },
                        onNavigate = onRouteSelected,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        AppTopBar(
                            route = selectedRoute,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = {
                                updateSetting(
                                    AppSettingKey.ThemeMode,
                                    if (isDarkTheme) {
                                        AppThemeMode.Light.name
                                    } else {
                                        AppThemeMode.Dark.name
                                    },
                                )
                            },
                        )
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            AppScreen(
                                route = selectedRoute,
                                taskRepository = taskRepository,
                                ideaRepository = ideaRepository,
                                jobRepository = jobRepository,
                                companyRepository = companyRepository,
                                timeEntryRepository = timeEntryRepository,
                                notificationRepository = notificationRepository,
                                applicationDataRepository = applicationDataRepository,
                                settings = settings,
                                settingsLoaded = settingsLoaded,
                                settingsError = settingsLoadFailed || settingsSaveFailed,
                                themeMode = themeMode,
                                language = language,
                                isSidebarCollapsed = isSidebarCollapsed,
                                onSettingChanged = ::updateSetting,
                                onSettingsRestored = ::reloadSettings,
                                onNavigate = onRouteSelected,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = if (maxWidth < AppDimensions.sidebarCollapseBreakpoint) {
                                            AppSpacing.lg
                                        } else {
                                            AppSpacing.xxl
                                        },
                                        vertical = AppSpacing.xxl,
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}