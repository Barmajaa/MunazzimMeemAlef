package com.barmajaa.munazzimmeemalef.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import kotlinx.coroutines.runBlocking
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TaskRepositoryIntegrationTest {
    @Test
    fun tasksCanBeCreatedUpdatedQueriedAndDeleted() = runBlocking {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        try {
            val repository = SqlDelightTaskRepository(databaseManager.database)
            val task = Task(
                id = "task-1",
                title = "Prepare release",
                status = TaskStatus.IN_PROGRESS,
                priority = TaskPriority.URGENT,
                category = "Work",
                dueAt = 100,
                createdAt = 10,
                updatedAt = 20,
            )

            repository.save(task)
            assertEquals(task, repository.findById(task.id))
            assertEquals(listOf(task), repository.getAll())

            val updatedTask = task.copy(title = "Ship release", updatedAt = 30)
            repository.save(updatedTask)
            assertEquals(listOf(updatedTask), repository.getAll())

            repository.delete(task.id)
            assertNull(repository.findById(task.id))
            assertEquals(emptyList(), repository.getAll())
        } finally {
            databaseManager.close()
        }
    }
}