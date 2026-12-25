package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateJobUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteJobUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.UpdateJobUseCase

class JobService(
    private val repository: JobRepository,
    companyRepository: CompanyRepository,
    private val errors: ApplicationErrorHandler,
) {
    private val createJob = CreateJobUseCase(repository, companyRepository)
    private val updateJob = UpdateJobUseCase(repository, companyRepository)
    private val deleteJob = DeleteJobUseCase(repository)

    suspend fun getAll(): List<Job> = errors.execute("JobService.getAll") { repository.getAll() }

    suspend fun findById(id: String): Job? = errors.execute("JobService.findById") { repository.findById(id) }

    suspend fun create(job: Job): Job = errors.execute("JobService.create") { createJob(job) }

    suspend fun update(job: Job): Job = errors.execute("JobService.update") { updateJob(job) }

    suspend fun delete(id: String) = errors.execute("JobService.delete") { deleteJob(id) }
}