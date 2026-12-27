package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BusinessUseCasesTest {
    private val tasks = InMemoryTaskRepository()
    private val ideas = InMemoryIdeaRepository()
    private val jobs = InMemoryJobRepository()
    private val companies = InMemoryCompanyRepository()
    private val timeEntries = InMemoryTimeEntryRepository()

    @Test
    fun taskAndIdeaCrudRejectsDuplicatesAndPreservesCreationTime() = runBlocking {
        val company = company()
        companies.save(company)
        val task = task(companyId = company.id)
        val createTask = CreateTaskUseCase(tasks, companies)
        val updateTask = UpdateTaskUseCase(tasks, companies)
        val deleteTask = DeleteTaskUseCase(tasks)

        assertEquals(task, createTask(task))
        assertIs<DomainException.EntityAlreadyExists>(captureException { createTask(task) })
        val updatedTask = updateTask(task.copy(title = "Updated", createdAt = 15, updatedAt = 18))
        assertEquals(task.createdAt, updatedTask.createdAt)
        assertEquals(task.updatedAt, updatedTask.updatedAt)
        assertEquals(listOf(updatedTask), GetTasksUseCase(tasks)())
        assertIs<DomainException.EntityNotFound>(captureException { updateTask(task.copy(id = "missing")) })
        deleteTask(task.id)
        assertTrue(tasks.getAll().isEmpty())

        val idea = Idea(id = "idea-1", title = "Learn pottery", createdAt = 10, updatedAt = 20)
        val createIdea = CreateIdeaUseCase(ideas)
        val updateIdea = UpdateIdeaUseCase(ideas)
        val deleteIdea = DeleteIdeaUseCase(ideas)
        createIdea(idea)
        assertIs<DomainException.EntityAlreadyExists>(captureException { createIdea(idea) })
        val updatedIdea = updateIdea(idea.copy(status = IdeaStatus.EXPLORING, createdAt = 15, updatedAt = 18))
        assertEquals(idea.createdAt, updatedIdea.createdAt)
        assertEquals(idea.updatedAt, updatedIdea.updatedAt)
        deleteIdea(idea.id)
        assertTrue(ideas.getAll().isEmpty())
    }

    @Test
    fun companyAndJobUseCasesEnforceUniqueNamesAndApplicationDates() = runBlocking {
        val company = company()
        val createCompany = CreateCompanyUseCase(companies)
        val updateCompany = UpdateCompanyUseCase(companies)
        val deleteCompany = DeleteCompanyUseCase(companies)
        createCompany(company)
        assertIs<DomainException.BusinessRuleViolation>(
            captureException { createCompany(company.copy(id = "company-2", name = " ACME ")) },
        )
        val updatedCompany = updateCompany(company.copy(name = "Acme Labs", createdAt = 15, updatedAt = 18))
        assertEquals(company.createdAt, updatedCompany.createdAt)
        assertEquals(company.updatedAt, updatedCompany.updatedAt)

        val createJob = CreateJobUseCase(jobs, companies)
        val updateJob = UpdateJobUseCase(jobs, companies)
        val deleteJob = DeleteJobUseCase(jobs)
        val job = Job(
            id = "job-1",
            title = "Designer",
            companyId = company.id,
            status = JobStatus.APPLIED,
            appliedAt = 30,
            followUpAt = 40,
            createdAt = 10,
            updatedAt = 20,
        )
        assertIs<DomainException.BusinessRuleViolation>(
            captureException { createJob(job.copy(appliedAt = 50, followUpAt = 40)) },
        )
        assertIs<DomainException.EntityNotFound>(
            captureException { createJob(job.copy(companyId = "missing")) },
        )
        createJob(job)
        val updatedJob = updateJob(job.copy(status = JobStatus.INTERVIEWING, createdAt = 15, updatedAt = 18))
        assertEquals(job.createdAt, updatedJob.createdAt)
        assertEquals(job.updatedAt, updatedJob.updatedAt)
        assertEquals(1, GetJobsUseCase(jobs)().size)
        deleteJob(job.id)
        deleteCompany(company.id)
        assertTrue(companies.getAll().isEmpty())
    }

    @Test
    fun companyUpdatesRejectNamesAlreadyOwnedByAnotherCompany() = runBlocking {
        val firstCompany = company()
        val secondCompany = Company("company-2", "Other", createdAt = 10, updatedAt = 20)
        companies.save(firstCompany)
        companies.save(secondCompany)
        val updateCompany = UpdateCompanyUseCase(companies)

        assertEquals(secondCompany, updateCompany(secondCompany.copy(name = "Other")))
        assertIs<DomainException.BusinessRuleViolation>(
            captureException { updateCompany(secondCompany.copy(name = "  ACME  ")) },
        )
        assertIs<DomainException.EntityNotFound>(
            captureException { updateCompany(secondCompany.copy(id = "missing")) },
        )
        Unit
    }

    @Test
    fun jobApplicationRulesAreEnforcedOnCreateAndUpdate() = runBlocking {
        val company = company()
        companies.save(company)
        val createJob = CreateJobUseCase(jobs, companies)
        val updateJob = UpdateJobUseCase(jobs, companies)
        val job = Job(
            id = "job-1",
            title = "Designer",
            companyId = company.id,
            status = JobStatus.APPLIED,
            appliedAt = 30,
            followUpAt = 30,
            createdAt = 10,
            updatedAt = 20,
        )

        assertIs<DomainException.BusinessRuleViolation>(
            captureException { createJob(job.copy(appliedAt = null)) },
        )
        assertEquals(job, createJob(job))
        assertIs<DomainException.BusinessRuleViolation>(
            captureException { updateJob(job.copy(status = JobStatus.INTERVIEWING, appliedAt = null)) },
        )
        assertIs<DomainException.EntityNotFound>(
            captureException { updateJob(job.copy(companyId = "missing")) },
        )
        Unit
    }

    @Test
    fun timeTrackingRequiresAnExistingTaskAndCannotStopBeforeStart() = runBlocking {
        val entry = TimeEntry(id = "entry-1", taskId = "task-1", startedAt = 100, createdAt = 100)
        val start = StartTimeTrackingUseCase(tasks, timeEntries)
        val stop = StopTimeTrackingUseCase(timeEntries)
        assertIs<DomainException.EntityNotFound>(captureException { start(entry) })

        tasks.save(task())
        assertEquals(entry, start(entry))
        assertIs<DomainException.BusinessRuleViolation>(captureException { stop(entry.id, 99) })
        assertTrue(stop(entry.id, 200))
        assertFalse(stop(entry.id, 201))

        val manualEntry = TimeEntry(
            id = "entry-2",
            taskId = "task-1",
            startedAt = 300,
            endedAt = 400,
            createdAt = 500,
            note = "Manual entry",
        )
        SaveTimeEntryUseCase(tasks, timeEntries)(manualEntry)
        assertEquals(listOf(manualEntry), GetTimeEntriesUseCase(timeEntries)("task-1").filter { it.id == manualEntry.id })
        DeleteTimeEntryUseCase(timeEntries)(manualEntry.id)
        assertTrue(timeEntries.getAll().none { it.id == manualEntry.id })
    }

    @Test
    fun searchCombinesTermsFiltersAndSortingAcrossEntityTypes() = runBlocking {
        val company = company()
        companies.save(company)
        tasks.save(task(companyId = company.id, title = "Write proposal", status = TaskStatus.IN_PROGRESS))
        tasks.save(task(id = "task-2", title = "Buy groceries", status = TaskStatus.TODO, dueAt = null))
        ideas.save(Idea(id = "idea-1", title = "Garden", description = "Community vegetables", createdAt = 1, updatedAt = 2))
        jobs.save(
            Job(
                id = "job-1",
                title = "Product designer",
                companyId = company.id,
                status = JobStatus.SAVED,
                location = "Remote",
                createdAt = 1,
                updatedAt = 2,
            ),
        )
        val search = SearchAndFilterUseCase(tasks, ideas, jobs, companies)

        assertEquals(
            listOf("task-1"),
            search.tasks(
                TaskSearchCriteria(
                    query = "acme proposal",
                    status = TaskStatus.IN_PROGRESS,
                    priority = TaskPriority.HIGH,
                    sortBy = TaskSortOrder.Title,
                ),
            ).map { it.id },
        )
        assertEquals(listOf("idea-1"), search.ideas(IdeaSearchCriteria(query = "community VEGETABLES")).map { it.id })
        assertEquals(listOf("job-1"), search.jobs(JobSearchCriteria(query = "acme remote")).map { it.id })
        assertEquals(listOf(company.id), search.companies(CompanySearchCriteria(query = "acme example")).map { it.id })
    }

    @Test
    fun jobSearchDoesNotLoadCompanyNamesUnlessQueryUsesThem() = runBlocking {
        val company = company()
        companies.save(company)
        jobs.save(
            Job(
                id = "job-1",
                title = "Product designer",
                companyId = company.id,
                status = JobStatus.SAVED,
                createdAt = 1,
                updatedAt = 2,
            ),
        )
        val search = SearchAndFilterUseCase(tasks, ideas, jobs, companies)

        assertEquals(listOf("job-1"), search.jobs().map { it.id })
        assertEquals(0, companies.getAllCalls)
        assertEquals(listOf("job-1"), search.jobs(JobSearchCriteria(query = "Acme")).map { it.id })
        assertEquals(1, companies.getAllCalls)
    }

    @Test
    fun dashboardAggregatesStatusesUpcomingTasksAndElapsedTime() = runBlocking {
        tasks.save(task(id = "overdue", dueAt = 99))
        tasks.save(task(id = "upcoming", dueAt = 150, status = TaskStatus.IN_PROGRESS))
        tasks.save(task(id = "completed", dueAt = 150, status = TaskStatus.DONE))
        tasks.save(task(id = "cancelled", dueAt = 80, status = TaskStatus.CANCELLED))
        ideas.save(Idea(id = "idea-1", title = "Idea", createdAt = 1, updatedAt = 1))
        companies.save(company())
        jobs.save(
            Job(
                id = "job-1",
                title = "Designer",
                status = JobStatus.OFFER,
                appliedAt = 1,
                createdAt = 1,
                updatedAt = 500,
            ),
        )
        timeEntries.save(TimeEntry(id = "done", taskId = "upcoming", startedAt = 100, endedAt = 200, createdAt = 100))
        timeEntries.save(TimeEntry(id = "active", taskId = "upcoming", startedAt = 300, createdAt = 300))

        val result = GetDashboardDataUseCase(tasks, ideas, jobs, companies, timeEntries)(
            now = 400,
            startOfToday = 100,
            upcomingThrough = 200,
        )

        assertEquals(4, result.totalTasks)
        assertEquals(1, result.inProgressTasks)
        assertEquals(1, result.completedTasks)
        assertEquals(1, result.overdueTasks)
        assertEquals(listOf("upcoming"), result.upcomingTasks.map { it.id })
        assertEquals(1, result.totalIdeas)
        assertEquals(1, result.activeJobs)
        assertEquals(1, result.totalCompanies)
        assertEquals(5, result.recentActivities.size)
        assertEquals(DashboardEntityType.Job, result.recentActivities.first().entityType)
        assertEquals(2, result.totalTimeEntries)
        assertEquals(1, result.activeTimeEntries)
        assertEquals(200L, result.totalTrackedMillis)
    }

    private suspend fun captureException(block: suspend () -> Unit): Throwable? = try {
        block()
        null
    } catch (exception: Throwable) {
        exception
    }

    private fun company() = Company(
        id = "company-1",
        name = "Acme",
        website = "https://acme.example",
        createdAt = 10,
        updatedAt = 20,
    )

    private fun task(
        id: String = "task-1",
        companyId: String? = null,
        title: String = "Prepare release",
        status: TaskStatus = TaskStatus.TODO,
        priority: TaskPriority = TaskPriority.HIGH,
        dueAt: Long? = 100,
    ) = Task(
        id = id,
        title = title,
        status = status,
        priority = priority,
        companyId = companyId,
        dueAt = dueAt,
        createdAt = 10,
        updatedAt = 20,
    )
}

private class InMemoryTaskRepository : TaskRepository {
    private val values = linkedMapOf<String, Task>()

    override suspend fun getAll(): List<Task> = values.values.toList()
    override suspend fun findById(id: String): Task? = values[id]
    override suspend fun save(task: Task) {
        values[task.id] = task
    }
    override suspend fun delete(id: String) {
        values.remove(id)
    }
}

private class InMemoryIdeaRepository : IdeaRepository {
    private val values = linkedMapOf<String, Idea>()

    override suspend fun getAll(): List<Idea> = values.values.toList()
    override suspend fun findById(id: String): Idea? = values[id]
    override suspend fun save(idea: Idea) {
        values[idea.id] = idea
    }
    override suspend fun delete(id: String) {
        values.remove(id)
    }
}

private class InMemoryJobRepository : JobRepository {
    private val values = linkedMapOf<String, Job>()

    override suspend fun getAll(): List<Job> = values.values.toList()
    override suspend fun findById(id: String): Job? = values[id]
    override suspend fun save(job: Job) {
        values[job.id] = job
    }
    override suspend fun delete(id: String) {
        values.remove(id)
    }
}

private class InMemoryCompanyRepository : CompanyRepository {
    private val values = linkedMapOf<String, Company>()
    var getAllCalls = 0
        private set

    override suspend fun getAll(): List<Company> {
        getAllCalls++
        return values.values.toList()
    }
    override suspend fun findById(id: String): Company? = values[id]
    override suspend fun save(company: Company) {
        values[company.id] = company
    }
    override suspend fun delete(id: String) {
        values.remove(id)
    }
}

private class InMemoryTimeEntryRepository : TimeEntryRepository {
    private val values = linkedMapOf<String, TimeEntry>()

    override suspend fun getAll(): List<TimeEntry> = values.values.toList()
    override suspend fun getForTask(taskId: String): List<TimeEntry> = values.values.filter { it.taskId == taskId }
    override suspend fun save(timeEntry: TimeEntry) {
        values[timeEntry.id] = timeEntry
    }
    override suspend fun finish(id: String, endedAt: Long): Boolean {
        val entry = values[id] ?: return false
        if (entry.endedAt != null || endedAt < entry.startedAt) return false
        values[id] = entry.copy(endedAt = endedAt)
        return true
    }
    override suspend fun delete(id: String) {
        values.remove(id)
    }
}