package com.barmajaa.munazzimmeemalef.application

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.application.error.ApplicationException
import com.barmajaa.munazzimmeemalef.application.logging.AppLogLevel
import com.barmajaa.munazzimmeemalef.application.logging.AppLogger
import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.model.ApplicationDataSummary
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.Notification
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskProject
import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import com.barmajaa.munazzimmeemalef.domain.repository.ApplicationDataRepository
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.NotificationRepository
import com.barmajaa.munazzimmeemalef.domain.repository.SettingsRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskProjectRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ApplicationServicesTest {
    @Test
    fun applicationServicesCoordinateEntityWorkflows() = runBlocking {
        val taskRepository = MemoryTaskRepository()
        val taskProjectRepository = MemoryTaskProjectRepository()
        val ideaRepository = MemoryIdeaRepository()
        val jobRepository = MemoryJobRepository()
        val companyRepository = MemoryCompanyRepository()
        val timeEntryRepository = MemoryTimeEntryRepository()
        val notificationRepository = MemoryNotificationRepository()
        val settingsRepository = MemorySettingsRepository()
        val applicationDataRepository = MemoryApplicationDataRepository()
        val services = ApplicationServices(
            taskRepository = taskRepository,
            taskProjectRepository = taskProjectRepository,
            ideaRepository = ideaRepository,
            jobRepository = jobRepository,
            companyRepository = companyRepository,
            timeEntryRepository = timeEntryRepository,
            notificationRepository = notificationRepository,
            settingsRepository = settingsRepository,
            applicationDataRepository = applicationDataRepository,
            logger = RecordingLogger(),
        )

        val company = Company("company-1", "Acme", createdAt = 1, updatedAt = 1)
        services.companies.create(company)
        assertEquals(company, services.companies.findById(company.id))
        val idea = Idea("idea-1", "Learn pottery", createdAt = 1, updatedAt = 1)
        services.ideas.create(idea)
        val taskProject = TaskProject(
            "project-1",
            "Release",
            company.id,
            ideaId = idea.id,
            createdAt = 1,
            updatedAt = 1,
        )
        services.taskProjects.create(taskProject)
        assertEquals(taskProject, services.taskProjects.findById(taskProject.id))
        assertIs<DomainException.EntityNotFound>(captureException {
            services.taskProjects.create(taskProject.copy(id = "project-2", ideaId = "missing-idea"))
        })
        val task = Task(
            "task-1",
            "Prepare release",
            companyId = company.id,
            taskProjectId = taskProject.id,
            createdAt = 1,
            updatedAt = 1,
        )
        services.tasks.create(task)
        assertEquals(listOf(task), services.tasks.getAll())
        assertIs<DomainException.EntityNotFound>(captureException {
            services.tasks.create(task.copy(id = "task-3", taskProjectId = "missing-project"))
        })
        assertIs<DomainException.EntityNotFound>(captureException {
            services.tasks.create(task.copy(id = "task-2", companyId = "missing"))
        })

        assertEquals(idea, services.ideas.findById(idea.id))
        val job = Job("job-1", "Designer", companyId = company.id, createdAt = 1, updatedAt = 1)
        services.jobs.create(job)
        assertEquals(listOf(job), services.jobs.getAll())

        val entry = TimeEntry("entry-1", task.id, startedAt = 10, createdAt = 10)
        services.timeTracking.start(entry)
        assertEquals(listOf(entry), services.timeTracking.getForTask(task.id))
        assertTrue(services.timeTracking.stop(entry.id, endedAt = 20))
        assertEquals(20L, services.timeTracking.getAll().single().endedAt)

        val notification = Notification("notification-1", "Reminder", "Review the task", createdAt = 1)
        services.notifications.create(notification)
        assertEquals(listOf(notification), services.notifications.getUnread())
        assertTrue(services.notifications.markAsRead(notification.id, readAt = 2))
        assertFalse(services.notifications.markAsRead(notification.id, readAt = 3))
        assertTrue(services.notifications.getUnread().isEmpty())
        services.notifications.create(notification.copy(id = "notification-2", createdAt = 4))
        assertEquals(1, services.notifications.markAllAsRead(readAt = 3))
        assertEquals(4L, services.notifications.getAll().last().readAt)

        val setting = AppSetting("theme", "Dark", updatedAt = 1)
        services.settings.save(setting)
        assertEquals(listOf(setting), services.settings.getAll())
        assertEquals(ApplicationDataSummary(0, 0, 0, 0, 0, 0), services.settings.getDataSummary())
        services.settings.clearUserData()
        assertTrue(applicationDataRepository.wasCleared)
        assertEquals(setting, services.settings.findByKey(setting.key))
    }

    @Test
    fun taskBatchesValidateAllItemsBeforeSaving() = runBlocking {
        val taskRepository = MemoryTaskRepository()
        val services = ApplicationServices(
            taskRepository = taskRepository,
            taskProjectRepository = MemoryTaskProjectRepository(),
            ideaRepository = MemoryIdeaRepository(),
            jobRepository = MemoryJobRepository(),
            companyRepository = MemoryCompanyRepository(),
            timeEntryRepository = MemoryTimeEntryRepository(),
            notificationRepository = MemoryNotificationRepository(),
            settingsRepository = MemorySettingsRepository(),
            applicationDataRepository = MemoryApplicationDataRepository(),
            logger = RecordingLogger(),
        )
        val firstTask = Task("task-1", "Task 1", createdAt = 1, updatedAt = 1)
        val secondTask = Task("task-2", "Task 2", createdAt = 1, updatedAt = 1)

        assertEquals(listOf(firstTask, secondTask), services.tasks.createAll(listOf(firstTask, secondTask)))
        assertEquals(listOf(firstTask, secondTask), services.tasks.getAll())

        assertIs<DomainException.EntityNotFound>(captureException {
            services.tasks.createAll(listOf(Task("task-3", "Task 3", companyId = "missing", createdAt = 1, updatedAt = 1)))
        })
        assertEquals(listOf(firstTask, secondTask), services.tasks.getAll())
    }

    @Test
    fun errorHandlerLogsAndWrapsUnexpectedFailuresButPreservesDomainErrorsAndCancellation() = runBlocking {
        val logger = RecordingLogger()
        val errorHandler = ApplicationErrorHandler(logger)
        val failure = IllegalStateException("storage detail")

        val wrapped = captureException {
            errorHandler.execute("TaskService.getAll") { throw failure }
        }
        assertIs<ApplicationException.OperationFailed>(wrapped)
        assertEquals("TaskService.getAll", (wrapped as ApplicationException.OperationFailed).operation)
        assertEquals(AppLogLevel.ERROR, logger.levels.last())
        assertFalse(logger.messages.last().contains("storage detail"))

        val domainFailure = DomainException.EntityNotFound("Task", "missing")
        assertEquals(domainFailure, captureException {
            errorHandler.execute("TaskService.findById") { throw domainFailure }
        })
        assertEquals(AppLogLevel.WARN, logger.levels.last())

        val cancellation = CancellationException("cancelled")
        assertEquals(cancellation, captureException {
            errorHandler.execute<Unit>("TaskService.getAll") { throw cancellation }
        })
    }

    private suspend fun captureException(action: suspend () -> Any?): Throwable? = try {
        action()
        null
    } catch (exception: Throwable) {
        exception
    }
}

private class RecordingLogger : AppLogger {
    val levels = mutableListOf<AppLogLevel>()
    val messages = mutableListOf<String>()

    override fun log(level: AppLogLevel, tag: String, message: String, exception: Throwable?) {
        levels += level
        messages += message
    }
}

private class MemoryTaskRepository : TaskRepository {
    private val values = linkedMapOf<String, Task>()
    override suspend fun getAll() = values.values.toList()
    override suspend fun findById(id: String) = values[id]
    override suspend fun save(task: Task) { values[task.id] = task }
    override suspend fun delete(id: String) { values.remove(id) }
}

private class MemoryTaskProjectRepository : TaskProjectRepository {
    private val values = linkedMapOf<String, TaskProject>()
    override suspend fun getAll() = values.values.toList()
    override suspend fun findById(id: String) = values[id]
    override suspend fun save(taskProject: TaskProject) { values[taskProject.id] = taskProject }
    override suspend fun delete(id: String) { values.remove(id) }
}

private class MemoryIdeaRepository : IdeaRepository {
    private val values = linkedMapOf<String, Idea>()
    override suspend fun getAll() = values.values.toList()
    override suspend fun findById(id: String) = values[id]
    override suspend fun save(idea: Idea) { values[idea.id] = idea }
    override suspend fun delete(id: String) { values.remove(id) }
}

private class MemoryJobRepository : JobRepository {
    private val values = linkedMapOf<String, Job>()
    override suspend fun getAll() = values.values.toList()
    override suspend fun findById(id: String) = values[id]
    override suspend fun save(job: Job) { values[job.id] = job }
    override suspend fun delete(id: String) { values.remove(id) }
}

private class MemoryCompanyRepository : CompanyRepository {
    private val values = linkedMapOf<String, Company>()
    override suspend fun getAll() = values.values.toList()
    override suspend fun findById(id: String) = values[id]
    override suspend fun save(company: Company) { values[company.id] = company }
    override suspend fun delete(id: String) { values.remove(id) }
}

private class MemoryTimeEntryRepository : TimeEntryRepository {
    private val values = linkedMapOf<String, TimeEntry>()
    override suspend fun getAll() = values.values.toList()
    override suspend fun getForTask(taskId: String) = values.values.filter { it.taskId == taskId }
    override suspend fun save(timeEntry: TimeEntry) { values[timeEntry.id] = timeEntry }
    override suspend fun finish(id: String, endedAt: Long): Boolean {
        val entry = values[id] ?: return false
        if (entry.endedAt != null) return false
        values[id] = entry.copy(endedAt = endedAt)
        return true
    }
    override suspend fun delete(id: String) { values.remove(id) }
}

private class MemoryNotificationRepository : NotificationRepository {
    private val values = linkedMapOf<String, Notification>()
    override suspend fun getAll() = values.values.toList()
    override suspend fun getUnread() = values.values.filter { it.readAt == null }
    override suspend fun save(notification: Notification) { values[notification.id] = notification }
    override suspend fun markAsRead(id: String, readAt: Long): Boolean {
        val notification = values[id] ?: return false
        if (notification.readAt != null) return false
        values[id] = notification.copy(readAt = readAt)
        return true
    }
    override suspend fun delete(id: String) { values.remove(id) }
}

private class MemorySettingsRepository : SettingsRepository {
    private val values = linkedMapOf<String, AppSetting>()
    override suspend fun getAll() = values.values.toList()
    override suspend fun findByKey(key: String) = values[key]
    override suspend fun save(setting: AppSetting) { values[setting.key] = setting }
    override suspend fun delete(key: String) { values.remove(key) }
}

private class MemoryApplicationDataRepository : ApplicationDataRepository {
    var wasCleared = false
    override suspend fun getSummary() = ApplicationDataSummary(0, 0, 0, 0, 0, 0)
    override suspend fun clearAll() { wasCleared = true }
}