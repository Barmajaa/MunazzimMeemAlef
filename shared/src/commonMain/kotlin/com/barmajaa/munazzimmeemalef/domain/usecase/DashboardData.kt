package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.model.Task

enum class DashboardEntityType {
    Task,
    Idea,
    Job,
    Company,
}

data class DashboardActivity(
    val id: String,
    val title: String,
    val entityType: DashboardEntityType,
    val updatedAt: Long,
)

data class DashboardData(
    val totalTasks: Int,
    val toDoTasks: Int,
    val inProgressTasks: Int,
    val completedTasks: Int,
    val overdueTasks: Int,
    val upcomingTasks: List<Task>,
    val recentActivities: List<DashboardActivity>,
    val totalIdeas: Int,
    val activeJobs: Int,
    val totalCompanies: Int,
    val totalTimeEntries: Int,
    val activeTimeEntries: Int,
    val totalTrackedMillis: Long,
)