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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.NotificationRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import com.barmajaa.munazzimmeemalef.presentation.components.AppTopBar
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.navigation.NavigationSidebar
import com.barmajaa.munazzimmeemalef.presentation.screens.AppScreen
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode
import com.barmajaa.munazzimmeemalef.presentation.theme.MunazzimTheme

@Composable
fun App(
    taskRepository: TaskRepository,
    ideaRepository: IdeaRepository,
    jobRepository: JobRepository,
    companyRepository: CompanyRepository,
    timeEntryRepository: TimeEntryRepository,
    notificationRepository: NotificationRepository,
) {
    var selectedRoute by remember { mutableStateOf(AppRoute.Home) }
    var themeMode by remember { mutableStateOf(AppThemeMode.System) }
    var isSidebarCollapsed by remember { mutableStateOf(false) }
    val isSystemDarkTheme = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.System -> isSystemDarkTheme
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }

    MunazzimTheme(themeMode = themeMode) {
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
                        onToggleCollapse = { isSidebarCollapsed = !isSidebarCollapsed },
                        onNavigate = { selectedRoute = it },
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
                                themeMode = if (isDarkTheme) {
                                    AppThemeMode.Light
                                } else {
                                    AppThemeMode.Dark
                                }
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
                                themeMode = themeMode,
                                onThemeModeChanged = { themeMode = it },
                                onNavigate = { selectedRoute = it },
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