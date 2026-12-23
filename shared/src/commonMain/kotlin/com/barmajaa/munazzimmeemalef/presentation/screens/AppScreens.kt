package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val compact = maxWidth < AppDimensions.dashboardWideBreakpoint
        if (compact) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                SummaryCard(
                    icon = AppRoute.Tasks.icon,
                    title = "Tasks in progress",
                    value = "0",
                    detail = "Nothing active yet",
                    modifier = Modifier.fillMaxWidth(),
                )
                SummaryCard(
                    icon = AppRoute.Ideas.icon,
                    title = "Ideas captured",
                    value = "0",
                    detail = "A place for your next big idea",
                    modifier = Modifier.fillMaxWidth(),
                )
                SummaryCard(
                    icon = AppRoute.Calendar.icon,
                    title = "Upcoming events",
                    value = "0",
                    detail = "Your schedule is clear",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                SummaryCard(
                    icon = AppRoute.Tasks.icon,
                    title = "Tasks in progress",
                    value = "0",
                    detail = "Nothing active yet",
                    modifier = Modifier.weight(1f),
                )
                SummaryCard(
                    icon = AppRoute.Ideas.icon,
                    title = "Ideas captured",
                    value = "0",
                    detail = "A place for your next big idea",
                    modifier = Modifier.weight(1f),
                )
                SummaryCard(
                    icon = AppRoute.Calendar.icon,
                    title = "Upcoming events",
                    value = "0",
                    detail = "Your schedule is clear",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        Text(
            text = "Quick actions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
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
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    QuickAction(icon = Icons.Filled.Add, label = "Plan a task") {
                        onNavigate(AppRoute.Tasks)
                    }
                    QuickAction(icon = Icons.Filled.Lightbulb, label = "Capture an idea") {
                        onNavigate(AppRoute.Ideas)
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        Text(
            text = "Coming up",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        EmptyState(
            icon = AppRoute.Calendar.icon,
            title = "Your day is open",
            description = "Tasks and events you add will show up here.",
        )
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