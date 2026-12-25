package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository

class CreateJobUseCase(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
) {
    suspend operator fun invoke(job: Job): Job {
        if (jobRepository.findById(job.id) != null) {
            throw DomainException.EntityAlreadyExists("Job", job.id)
        }
        validateJob(job)
        ensureCompanyExists(job.companyId)
        jobRepository.save(job)
        return job
    }

    private suspend fun ensureCompanyExists(companyId: String?) {
        if (companyId != null && companyRepository.findById(companyId) == null) {
            throw DomainException.EntityNotFound("Company", companyId)
        }
    }
}

class UpdateJobUseCase(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
) {
    suspend operator fun invoke(job: Job): Job {
        val existing = jobRepository.findById(job.id)
            ?: throw DomainException.EntityNotFound("Job", job.id)
        validateJob(job)
        if (job.companyId != null && companyRepository.findById(job.companyId) == null) {
            throw DomainException.EntityNotFound("Company", job.companyId)
        }
        val updatedJob = job.copy(
            createdAt = existing.createdAt,
            updatedAt = maxOf(job.updatedAt, existing.updatedAt),
        )
        jobRepository.save(updatedJob)
        return updatedJob
    }
}

class DeleteJobUseCase(
    private val jobRepository: JobRepository,
) {
    suspend operator fun invoke(id: String) {
        if (jobRepository.findById(id) == null) {
            throw DomainException.EntityNotFound("Job", id)
        }
        jobRepository.delete(id)
    }
}

class GetJobsUseCase(
    private val jobRepository: JobRepository,
) {
    suspend operator fun invoke(): List<Job> = jobRepository.getAll()
}

private fun validateJob(job: Job) {
    if (job.status != JobStatus.SAVED && job.appliedAt == null) {
        throw DomainException.BusinessRuleViolation("A job must have an application date after it leaves the saved status.")
    }
    if (job.appliedAt != null && job.followUpAt != null && job.followUpAt < job.appliedAt) {
        throw DomainException.BusinessRuleViolation("A follow-up date cannot precede the application date.")
    }
}