package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository

enum class TaskSortOrder {
    DueDate,
    Priority,
    Title,
    RecentlyUpdated,
}

enum class IdeaSortOrder {
    RecentlyUpdated,
    RecentlyCreated,
    Title,
}

enum class JobSortOrder {
    RecentlyUpdated,
    RecentlyCreated,
    FollowUpDate,
    Title,
}

enum class CompanySortOrder {
    Name,
    RecentlyUpdated,
}

data class TaskSearchCriteria(
    val query: String = "",
    val status: TaskStatus? = null,
    val priority: TaskPriority? = null,
    val category: String? = null,
    val companyId: String? = null,
    val dueAtOrAfter: Long? = null,
    val dueAtOrBefore: Long? = null,
    val sortBy: TaskSortOrder = TaskSortOrder.DueDate,
) {
    init {
        require(category == null || category.isNotBlank())
        require(companyId == null || companyId.isNotBlank())
        require(dueAtOrAfter == null || dueAtOrAfter >= 0)
        require(dueAtOrBefore == null || dueAtOrBefore >= 0)
        require(dueAtOrAfter == null || dueAtOrBefore == null || dueAtOrAfter <= dueAtOrBefore)
    }
}

data class IdeaSearchCriteria(
    val query: String = "",
    val status: IdeaStatus? = null,
    val category: String? = null,
    val sortBy: IdeaSortOrder = IdeaSortOrder.RecentlyUpdated,
) {
    init {
        require(category == null || category.isNotBlank())
    }
}

data class JobSearchCriteria(
    val query: String = "",
    val status: JobStatus? = null,
    val companyId: String? = null,
    val sortBy: JobSortOrder = JobSortOrder.RecentlyUpdated,
) {
    init {
        require(companyId == null || companyId.isNotBlank())
    }
}

data class CompanySearchCriteria(
    val query: String = "",
    val industry: String? = null,
    val sortBy: CompanySortOrder = CompanySortOrder.Name,
) {
    init {
        require(industry == null || industry.isNotBlank())
    }
}

class SearchAndFilterUseCase(
    private val taskRepository: TaskRepository,
    private val ideaRepository: IdeaRepository,
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
) {
    suspend fun tasks(criteria: TaskSearchCriteria = TaskSearchCriteria()): List<Task> {
        val companyNames = if (criteria.query.isBlank()) {
            emptyMap()
        } else {
            companyRepository.getAll().associate { it.id to it.name }
        }
        val matchingTasks = taskRepository.getAll().filter { task ->
            matchesSearch(criteria.query, task.title, task.description, task.category, task.companyId?.let(companyNames::get)) &&
                (criteria.status == null || task.status == criteria.status) &&
                (criteria.priority == null || task.priority == criteria.priority) &&
                (criteria.category == null || task.category.equals(criteria.category, ignoreCase = true)) &&
                (criteria.companyId == null || task.companyId == criteria.companyId) &&
                (criteria.dueAtOrAfter == null || (task.dueAt != null && task.dueAt >= criteria.dueAtOrAfter)) &&
                (criteria.dueAtOrBefore == null || (task.dueAt != null && task.dueAt <= criteria.dueAtOrBefore))
        }
        return when (criteria.sortBy) {
            TaskSortOrder.DueDate -> matchingTasks.sortedWith(
                compareBy<Task> { it.dueAt ?: Long.MAX_VALUE }.thenBy { it.title.lowercase() },
            )
            TaskSortOrder.Priority -> matchingTasks.sortedWith(
                compareByDescending<Task> { it.priority.ordinal }.thenBy { it.title.lowercase() },
            )
            TaskSortOrder.Title -> matchingTasks.sortedBy { it.title.lowercase() }
            TaskSortOrder.RecentlyUpdated -> matchingTasks.sortedWith(
                compareByDescending<Task> { it.updatedAt }.thenByDescending { it.createdAt },
            )
        }
    }

    suspend fun ideas(criteria: IdeaSearchCriteria = IdeaSearchCriteria()): List<Idea> {
        val matchingIdeas = ideaRepository.getAll().filter { idea ->
            matchesSearch(criteria.query, idea.title, idea.description, idea.category) &&
                (criteria.status == null || idea.status == criteria.status) &&
                (criteria.category == null || idea.category.equals(criteria.category, ignoreCase = true))
        }
        return when (criteria.sortBy) {
            IdeaSortOrder.RecentlyUpdated -> matchingIdeas.sortedWith(
                compareByDescending<Idea> { it.updatedAt }.thenByDescending { it.createdAt },
            )
            IdeaSortOrder.RecentlyCreated -> matchingIdeas.sortedWith(
                compareByDescending<Idea> { it.createdAt }.thenByDescending { it.updatedAt },
            )
            IdeaSortOrder.Title -> matchingIdeas.sortedBy { it.title.lowercase() }
        }
    }

    suspend fun jobs(criteria: JobSearchCriteria = JobSearchCriteria()): List<Job> {
        val companyNames = if (criteria.query.isBlank()) {
            emptyMap()
        } else {
            companyRepository.getAll().associate { it.id to it.name }
        }
        val matchingJobs = jobRepository.getAll().filter { job ->
            matchesSearch(
                criteria.query,
                job.title,
                job.description,
                job.location,
                job.postingUrl,
                job.companyId?.let(companyNames::get),
            ) &&
                (criteria.status == null || job.status == criteria.status) &&
                (criteria.companyId == null || job.companyId == criteria.companyId)
        }
        return when (criteria.sortBy) {
            JobSortOrder.RecentlyUpdated -> matchingJobs.sortedWith(
                compareByDescending<Job> { it.updatedAt }.thenByDescending { it.createdAt },
            )
            JobSortOrder.RecentlyCreated -> matchingJobs.sortedWith(
                compareByDescending<Job> { it.createdAt }.thenByDescending { it.updatedAt },
            )
            JobSortOrder.FollowUpDate -> matchingJobs.sortedWith(
                compareBy<Job> { it.followUpAt ?: Long.MAX_VALUE }.thenBy { it.title.lowercase() },
            )
            JobSortOrder.Title -> matchingJobs.sortedBy { it.title.lowercase() }
        }
    }

    suspend fun companies(criteria: CompanySearchCriteria = CompanySearchCriteria()): List<Company> {
        val matchingCompanies = companyRepository.getAll().filter { company ->
            matchesSearch(criteria.query, company.name, company.website, company.industry, company.notes) &&
                (criteria.industry == null || company.industry.equals(criteria.industry, ignoreCase = true))
        }
        return when (criteria.sortBy) {
            CompanySortOrder.Name -> matchingCompanies.sortedBy { it.name.lowercase() }
            CompanySortOrder.RecentlyUpdated -> matchingCompanies.sortedWith(
                compareByDescending<Company> { it.updatedAt }.thenBy { it.name.lowercase() },
            )
        }
    }
}

private fun matchesSearch(query: String, vararg values: String?): Boolean {
    val terms = query.trim().split(Regex("\\s+")).filter(String::isNotBlank)
    if (terms.isEmpty()) return true
    val searchableText = values.filterNotNull().joinToString(" ")
    return terms.all { searchableText.contains(it, ignoreCase = true) }
}