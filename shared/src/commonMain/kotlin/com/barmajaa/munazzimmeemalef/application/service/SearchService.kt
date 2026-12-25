package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.usecase.CompanySearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.IdeaSearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.JobSearchCriteria
import com.barmajaa.munazzimmeemalef.domain.usecase.SearchAndFilterUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.TaskSearchCriteria

class SearchService(
    private val search: SearchAndFilterUseCase,
    private val errors: ApplicationErrorHandler,
) {
    suspend fun tasks(criteria: TaskSearchCriteria = TaskSearchCriteria()): List<Task> =
        errors.execute("SearchService.tasks") { search.tasks(criteria) }

    suspend fun ideas(criteria: IdeaSearchCriteria = IdeaSearchCriteria()): List<Idea> =
        errors.execute("SearchService.ideas") { search.ideas(criteria) }

    suspend fun jobs(criteria: JobSearchCriteria = JobSearchCriteria()): List<Job> =
        errors.execute("SearchService.jobs") { search.jobs(criteria) }

    suspend fun companies(criteria: CompanySearchCriteria = CompanySearchCriteria()): List<Company> =
        errors.execute("SearchService.companies") { search.companies(criteria) }
}