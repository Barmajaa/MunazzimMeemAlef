package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.components.QuickAction
import com.barmajaa.munazzimmeemalef.presentation.components.SummaryCard
import com.barmajaa.munazzimmeemalef.presentation.components.ThemeModeOption
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode

@Composable
internal fun AppScreen(
    route: AppRoute,
    taskRepository: TaskRepository,
    themeMode: AppThemeMode,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxl),
    ) {
        when (route) {
            AppRoute.Home -> HomeScreen(onNavigate = onNavigate)
            AppRoute.Tasks -> TasksScreen(repository = taskRepository)
            AppRoute.Settings -> SettingsScreen(
                themeMode = themeMode,
                onThemeModeChanged = onThemeModeChanged,
            )
            else -> DestinationScreen(route = route)
        }
    }
}

@Composable
private fun HomeScreen(onNavigate: (AppRoute) -> Unit) {
    PageHeader(
        title = "Good morning",
        description = "A calm space to plan your day and keep your ideas moving.",
    )

    DashboardSection(title = "Task summary") {
        TaskSummaryCards(
            metrics = listOf(
                DashboardMetric(AppRoute.Tasks.icon, "Total tasks", "0", "No tasks added yet"),
                DashboardMetric(Icons.Filled.Schedule, "In progress", "0", "Tasks you start appear here"),
                DashboardMetric(Icons.Filled.CheckCircle, "Completed", "0", "Completed tasks appear here"),
                DashboardMetric(Icons.Filled.Warning, "Overdue", "0", "You are all caught up"),
            ),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < AppDimensions.dashboardWideBreakpoint) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxl)) {
                UpcomingTasksSection(onNavigate = onNavigate)
                RecentActivitiesSection()
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                Column(modifier = Modifier.weight(1f)) {
                    UpcomingTasksSection(onNavigate = onNavigate)
                }
                Column(modifier = Modifier.weight(1f)) {
                    RecentActivitiesSection()
                }
            }
        }
    }

    DashboardSection(title = "Time summary") {
        SummaryCard(
            icon = Icons.Filled.Schedule,
            title = "Time tracked",
            value = "0h 00m",
            detail = "Time entries will be summarized here.",
            modifier = Modifier.fillMaxWidth(),
        )
    }

    DashboardSection(title = "Quick actions") {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth < AppDimensions.actionStackBreakpoint) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    QuickAction(
                        icon = Icons.Filled.Add,
                        label = "Plan a task",
                        modifier = Modifier.fillMaxWidth(),
                    ) { onNavigate(AppRoute.Tasks) }
                    QuickAction(
                        icon = Icons.Filled.Lightbulb,
                        label = "Capture an idea",
                        modifier = Modifier.fillMaxWidth(),
                    ) { onNavigate(AppRoute.Ideas) }
                    QuickAction(
                        icon = AppRoute.Calendar.icon,
                        label = "Open calendar",
                        modifier = Modifier.fillMaxWidth(),
                    ) { onNavigate(AppRoute.Calendar) }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    QuickAction(
                        icon = Icons.Filled.Add,
                        label = "Plan a task",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate(AppRoute.Tasks) }
                    QuickAction(
                        icon = Icons.Filled.Lightbulb,
                        label = "Capture an idea",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate(AppRoute.Ideas) }
                    QuickAction(
                        icon = AppRoute.Calendar.icon,
                        label = "Open calendar",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate(AppRoute.Calendar) }
                }
            }
        }
    }
}

private data class DashboardMetric(
    val icon: ImageVector,
    val title: String,
    val value: String,
    val detail: String,
)

@Composable
private fun TaskSummaryCards(metrics: List<DashboardMetric>) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < AppDimensions.dashboardWideBreakpoint) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                metrics.forEach { metric ->
                    SummaryCard(
                        icon = metric.icon,
                        title = metric.title,
                        value = metric.value,
                        detail = metric.detail,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                metrics.forEach { metric ->
                    SummaryCard(
                        icon = metric.icon,
                        title = metric.title,
                        value = metric.value,
                        detail = metric.detail,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingTasksSection(onNavigate: (AppRoute) -> Unit) {
    DashboardSection(title = "Upcoming tasks") {
        EmptyState(
            icon = AppRoute.Tasks.icon,
            title = "No upcoming tasks",
            description = "Tasks with a due date will appear here.",
            actionLabel = "Plan a task",
            onAction = { onNavigate(AppRoute.Tasks) },
        )
    }
}

@Composable
private fun RecentActivitiesSection() {
    DashboardSection(title = "Recent activities") {
        EmptyState(
            icon = Icons.Filled.History,
            title = "No recent activity",
            description = "Your latest task, idea, and opportunity updates will appear here.",
        )
    }
}

@Composable
private fun DashboardSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

@Composable
private fun DestinationScreen(route: AppRoute) {
    PageHeader(
        title = route.title,
        description = route.description,
    )
    EmptyState(
        icon = route.icon,
        title = when (route) {
            AppRoute.Tasks -> "No tasks yet"
            AppRoute.Ideas -> "Your ideas start here"
            AppRoute.Jobs -> "No opportunities added"
            AppRoute.Calendar -> "Nothing on your calendar"
            AppRoute.Notifications -> "You are all caught up"
            else -> "Nothing here yet"
        },
        description = when (route) {
            AppRoute.Tasks -> "When you add tasks, you will be able to organize and track them here."
            AppRoute.Ideas -> "Save thoughts and inspiration here so you can return to them later."
            AppRoute.Jobs -> "Keep your job search organized by adding opportunities to this space."
            AppRoute.Calendar -> "Your planned tasks and events will appear here."
            AppRoute.Notifications -> "Reminders and updates will appear here when they are available."
            else -> route.description
        },
    )
}

@Composable
private fun SettingsScreen(
    themeMode: AppThemeMode,
    onThemeModeChanged: (AppThemeMode) -> Unit,
) {
    PageHeader(
        title = "Settings",
        description = "Make your workspace feel right for you.",
    )

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Choose how Munazzim looks on this device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val compact = maxWidth < AppDimensions.settingsWideBreakpoint
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppThemeMode.entries.forEach { mode ->
                        ThemeModeOption(
                            mode = mode,
                            selected = themeMode == mode,
                            onClick = { onThemeModeChanged(mode) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppThemeMode.entries.forEach { mode ->
                        ThemeModeOption(
                            mode = mode,
                            selected = themeMode == mode,
                            onClick = { onThemeModeChanged(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}