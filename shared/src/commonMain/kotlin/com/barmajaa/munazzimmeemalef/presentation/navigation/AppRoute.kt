package com.barmajaa.munazzimmeemalef.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppRoute(
    val path: String,
    val title: String,
    val icon: ImageVector,
    val description: String,
) {
    Home("home", "Home", Icons.Filled.Home, "Your personal overview"),
    Tasks("tasks", "Tasks", Icons.Filled.TaskAlt, "Plan and track your tasks"),
    Ideas("ideas", "Ideas", Icons.Filled.Lightbulb, "Capture ideas and inspiration"),
    Jobs("jobs", "Jobs", Icons.Filled.Work, "Organize your job search"),
    Calendar("calendar", "Calendar", Icons.Filled.CalendarMonth, "See what is coming up"),
    Notifications("notifications", "Notifications", Icons.Filled.Notifications, "Updates and reminders"),
    Settings("settings", "Settings", Icons.Filled.Settings, "Personalize your workspace");

    companion object {
        fun fromPath(path: String): AppRoute =
            entries.firstOrNull { it.path == path } ?: Home
    }
}