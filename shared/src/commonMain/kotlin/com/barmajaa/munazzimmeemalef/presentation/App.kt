package com.barmajaa.munazzimmeemalef.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.barmajaa.munazzimmeemalef.application.ApplicationServices
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.model.AppSettingKey
import com.barmajaa.munazzimmeemalef.presentation.components.AppTopBar
import com.barmajaa.munazzimmeemalef.presentation.components.AppVerticalScrollArea
import com.barmajaa.munazzimmeemalef.presentation.components.AppWindowChromeState
import com.barmajaa.munazzimmeemalef.presentation.components.AppWindowFrame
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
    services: ApplicationServices,
    selectedRoute: AppRoute,
    onRouteSelected: (AppRoute) -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit,
    windowChrome: AppWindowChromeState? = null,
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

    LaunchedEffect(services.settings) {
        try {
            settings = services.settings.getAll().associate { it.key to it.value }
            onRouteSelected(AppRoute.fromPath(settings[AppSettingKey.DefaultRoute].orEmpty()))
            isSidebarCollapsed = settings[AppSettingKey.SidebarCollapsed].toBoolean()
        } catch (exception: Exception) {
            exception.rethrowIfCancellation()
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
                services.settings.save(AppSetting(key, value, currentTimeMillis()))
                settingsSaveFailed = false
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
                settingsSaveFailed = true
            }
        }
    }

    suspend fun reloadSettings() {
        settings = services.settings.getAll().associate { it.key to it.value }
        onRouteSelected(AppRoute.fromPath(settings[AppSettingKey.DefaultRoute].orEmpty()))
        isSidebarCollapsed = settings[AppSettingKey.SidebarCollapsed].toBoolean()
        settingsLoadFailed = false
        settingsSaveFailed = false
    }

    MunazzimTheme(themeMode = themeMode, language = language) {
        val appContent: @Composable () -> Unit = {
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
                            showBreadcrumb = windowChrome == null,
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
                        AppVerticalScrollArea(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            fillViewport = true,
                        ) {
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                AppScreen(
                                    route = selectedRoute,
                                    services = services,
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

        if (windowChrome != null) {
            AppWindowFrame(
                route = selectedRoute,
                chrome = windowChrome,
                content = appContent,
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground,
                content = appContent,
            )
        }
    }
}