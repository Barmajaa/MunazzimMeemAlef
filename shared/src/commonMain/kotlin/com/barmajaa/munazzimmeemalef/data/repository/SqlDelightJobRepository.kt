package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightJobRepository(
    private val database: AppDatabase,
) : JobRepository {
    override suspend fun getAll(): List<Job> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectAllJobs().executeAsList().map { row ->
            Job(
                id = row.id,
                title = row.title,
                companyId = row.companyId,
                description = row.description,
                status = JobStatus.valueOf(row.status),
                location = row.location,
                postingUrl = row.postingUrl,
                appliedAt = row.appliedAt,
                followUpAt = row.followUpAt,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
            )
        }
    }

    override suspend fun findById(id: String): Job? = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectJobById(id).executeAsOneOrNull()?.let { row ->
            Job(
                id = row.id,
                title = row.title,
                companyId = row.companyId,
                description = row.description,
                status = JobStatus.valueOf(row.status),
                location = row.location,
                postingUrl = row.postingUrl,
                appliedAt = row.appliedAt,
                followUpAt = row.followUpAt,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
            )
        }
    }

    override suspend fun save(job: Job) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.upsertJob(
                job.id,
                job.companyId,
                job.title,
                job.description,
                job.status.name,
                job.location,
                job.postingUrl,
                job.appliedAt,
                job.followUpAt,
                job.createdAt,
                job.updatedAt,
            )
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.deleteJob(id)
        }
    }
}