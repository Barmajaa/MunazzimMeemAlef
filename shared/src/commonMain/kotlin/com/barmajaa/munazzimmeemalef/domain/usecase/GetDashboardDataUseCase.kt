package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository

class GetDashboardDataUseCase(
    private val taskRepository: TaskRepository,
    private val ideaRepository: IdeaRepository,
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
    private val timeEntryRepository: TimeEntryRepository,
) {
    suspend operator fun invoke(
        now: Long,
        startOfToday: Long,
        upcomingThrough: Long = now + DEFAULT_UPCOMING_WINDOW_MILLIS,
    ): DashboardData {
        require(now >= 0)
        require(startOfToday in 0..now)
        require(upcomingThrough >= startOfToday)

        val tasks = taskRepository.getAll()
        val ideas = ideaRepository.getAll()
        val jobs = jobRepository.getAll()
        val companies = companyRepository.getAll()
        val entries = timeEntryRepository.getAll()
        val pendingTasks = tasks.filter { it.status != TaskStatus.DONE && it.status != TaskStatus.CANCELLED }
        val upcomingTasks = pendingTasks.filter { task ->
            task.dueAt != null && task.dueAt >= startOfToday && task.dueAt <= upcomingThrough
        }.sortedWith(compareBy({ it.dueAt }, { it.title.lowercase() }))

        return DashboardData(
            totalTasks = tasks.size,
            toDoTasks = tasks.count { it.status == TaskStatus.TODO },
            inProgressTasks = tasks.count { it.status == TaskStatus.IN_PROGRESS },
            completedTasks = tasks.count { it.status == TaskStatus.DONE },
            overdueTasks = pendingTasks.count { it.dueAt != null && it.dueAt < startOfToday },
            upcomingTasks = upcomingTasks,
            recentActivities = buildList {
                tasks.forEach { add(DashboardActivity(it.id, it.title, DashboardEntityType.Task, it.updatedAt)) }
                ideas.forEach { add(DashboardActivity(it.id, it.title, DashboardEntityType.Idea, it.updatedAt)) }
                jobs.forEach { add(DashboardActivity(it.id, it.title, DashboardEntityType.Job, it.updatedAt)) }
                companies.forEach { add(DashboardActivity(it.id, it.name, DashboardEntityType.Company, it.updatedAt)) }
            }.sortedWith(compareByDescending<DashboardActivity> { it.updatedAt }.thenBy { it.title.lowercase() }).take(5),
            totalIdeas = ideas.size,
            activeJobs = jobs.count {
                it.status == JobStatus.SAVED || it.status == JobStatus.APPLIED ||
                    it.status == JobStatus.INTERVIEWING || it.status == JobStatus.OFFER
            },
            totalCompanies = companies.size,
            totalTimeEntries = entries.size,
            activeTimeEntries = entries.count { it.endedAt == null },
            totalTrackedMillis = entries.sumOf { entry ->
                ((entry.endedAt ?: now) - entry.startedAt).coerceAtLeast(0L)
            },
        )
    }

    private companion object {
        const val DEFAULT_UPCOMING_WINDOW_MILLIS = 7L * 24 * 60 * 60 * 1000
    }
}