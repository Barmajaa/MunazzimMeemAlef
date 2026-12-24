package com.barmajaa.munazzimmeemalef.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.JobStatus
import kotlinx.coroutines.runBlocking
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JobRepositoryIntegrationTest {
    @Test
    fun jobsAndCompaniesCanBeCreatedUpdatedQueriedAndDeleted() = runBlocking {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        try {
            val companyRepository = SqlDelightCompanyRepository(databaseManager.database)
            val jobRepository = SqlDelightJobRepository(databaseManager.database)
            val company = Company(
                id = "company-1",
                name = "Acme",
                website = "https://acme.example",
                createdAt = 10,
                updatedAt = 10,
            )
            companyRepository.save(company)
            assertEquals(company, companyRepository.findById(company.id))

            val job = Job(
                id = "job-1",
                title = "Product designer",
                companyId = company.id,
                description = "Design accessible tools",
                status = JobStatus.APPLIED,
                location = "Remote",
                postingUrl = "https://acme.example/jobs/1",
                appliedAt = 20,
                followUpAt = 30,
                createdAt = 10,
                updatedAt = 20,
            )
            jobRepository.save(job)
            assertEquals(job, jobRepository.findById(job.id))
            assertEquals(listOf(job), jobRepository.getAll())

            val updatedJob = job.copy(status = JobStatus.INTERVIEWING, updatedAt = 40)
            jobRepository.save(updatedJob)
            assertEquals(listOf(updatedJob), jobRepository.getAll())

            jobRepository.delete(job.id)
            assertNull(jobRepository.findById(job.id))
            assertEquals(emptyList(), jobRepository.getAll())
        } finally {
            databaseManager.close()
        }
    }
}