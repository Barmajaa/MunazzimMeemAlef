package com.barmajaa.munazzimmeemalef.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology
import com.barmajaa.munazzimmeemalef.domain.model.TaskProject
import kotlinx.coroutines.runBlocking
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals

class TaskProjectRepositoryIntegrationTest {
    @Test
    fun taskProjectMethodologyCompanyAndTaskAssociationPersist() = runBlocking {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        try {
            val database = databaseManager.database
            val companyRepository = SqlDelightCompanyRepository(database)
            val ideaRepository = SqlDelightIdeaRepository(database)
            val taskProjectRepository = SqlDelightTaskProjectRepository(database)
            val taskRepository = SqlDelightTaskRepository(database)
            val company = Company("company-1", "Acme", createdAt = 1, updatedAt = 1)
            val idea = Idea("idea-1", "Launch strategy", createdAt = 1, updatedAt = 1)
            val taskProject = TaskProject(
                id = "task-project-1",
                name = "Launch",
                companyId = company.id,
                ideaId = idea.id,
                methodology = TaskManagementMethodology.SCRUM,
                createdAt = 2,
                updatedAt = 2,
            )
            val task = Task(
                id = "task-1",
                title = "Prepare release",
                companyId = company.id,
                taskProjectId = taskProject.id,
                createdAt = 3,
                updatedAt = 3,
            )

            companyRepository.save(company)
            ideaRepository.save(idea)
            taskProjectRepository.save(taskProject)
            taskRepository.save(task)

            assertEquals(taskProject, taskProjectRepository.findById(taskProject.id))
            assertEquals(listOf(taskProject), taskProjectRepository.getAll())
            assertEquals(task, taskRepository.findById(task.id))

            ideaRepository.delete(idea.id)
            assertEquals(null, taskProjectRepository.findById(taskProject.id)?.ideaId)

            taskProjectRepository.delete(taskProject.id)
            assertEquals(null, taskRepository.findById(task.id)?.taskProjectId)
        } finally {
            databaseManager.close()
        }
    }
}