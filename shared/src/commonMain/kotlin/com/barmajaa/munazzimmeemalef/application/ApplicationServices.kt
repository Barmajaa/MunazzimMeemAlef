package com.barmajaa.munazzimmeemalef.application

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.application.logging.AppLogger
import com.barmajaa.munazzimmeemalef.application.logging.ConsoleAppLogger
import com.barmajaa.munazzimmeemalef.application.service.CompanyService
import com.barmajaa.munazzimmeemalef.application.service.DashboardService
import com.barmajaa.munazzimmeemalef.application.service.IdeaService
import com.barmajaa.munazzimmeemalef.application.service.JobService
import com.barmajaa.munazzimmeemalef.application.service.NotificationService
import com.barmajaa.munazzimmeemalef.application.service.SearchService
import com.barmajaa.munazzimmeemalef.application.service.SettingsService
import com.barmajaa.munazzimmeemalef.application.service.TaskService
import com.barmajaa.munazzimmeemalef.application.service.TaskProjectService
import com.barmajaa.munazzimmeemalef.application.service.TimeTrackingService
import com.barmajaa.munazzimmeemalef.domain.repository.ApplicationDataRepository
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.NotificationRepository
import com.barmajaa.munazzimmeemalef.domain.repository.SettingsRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskProjectRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.GetDashboardDataUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.SearchAndFilterUseCase

class ApplicationServices(
    taskRepository: TaskRepository,
    taskProjectRepository: TaskProjectRepository,
    ideaRepository: IdeaRepository,
    jobRepository: JobRepository,
    companyRepository: CompanyRepository,
    timeEntryRepository: TimeEntryRepository,
    notificationRepository: NotificationRepository,
    settingsRepository: SettingsRepository,
    applicationDataRepository: ApplicationDataRepository,
    logger: AppLogger = ConsoleAppLogger(),
) {
    private val errors = ApplicationErrorHandler(logger)

    val tasks = TaskService(taskRepository, companyRepository, taskProjectRepository, errors)
    val taskProjects = TaskProjectService(taskProjectRepository, companyRepository, ideaRepository, errors)
    val ideas = IdeaService(ideaRepository, errors)
    val jobs = JobService(jobRepository, companyRepository, errors)
    val companies = CompanyService(companyRepository, errors)
    val timeTracking = TimeTrackingService(taskRepository, timeEntryRepository, errors)
    val notifications = NotificationService(notificationRepository, errors)
    val settings = SettingsService(settingsRepository, applicationDataRepository, errors)
    val search = SearchService(
        SearchAndFilterUseCase(taskRepository, ideaRepository, jobRepository, companyRepository),
        errors,
    )
    val dashboard = DashboardService(
        GetDashboardDataUseCase(taskRepository, ideaRepository, jobRepository, companyRepository, timeEntryRepository),
        errors,
    )
}