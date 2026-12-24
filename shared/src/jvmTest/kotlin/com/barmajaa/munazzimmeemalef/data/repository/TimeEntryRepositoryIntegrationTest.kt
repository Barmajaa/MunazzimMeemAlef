package com.barmajaa.munazzimmeemalef.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import kotlinx.coroutines.runBlocking
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TimeEntryRepositoryIntegrationTest {
    @Test
    fun entriesCanBeCreatedEditedFinishedQueriedAndDeleted() = runBlocking {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        try {
            val database = databaseManager.database
            val taskRepository = SqlDelightTaskRepository(database)
            val repository = SqlDelightTimeEntryRepository(database)
            taskRepository.save(Task(id = "task-1", title = "Plan release", createdAt = 1, updatedAt = 1))
            val entry = TimeEntry(
                id = "entry-1",
                taskId = "task-1",
                startedAt = 100,
                endedAt = 200,
                note = "Initial note",
                createdAt = 100,
            )

            repository.save(entry)
            assertEquals(listOf(entry), repository.getAll())
            assertEquals(listOf(entry), repository.getForTask("task-1"))

            val updated = entry.copy(startedAt = 120, endedAt = null, note = "Updated note")
            repository.save(updated)
            assertEquals(listOf(updated), repository.getAll())
            assertTrue(repository.finish(entry.id, 240))
            assertFalse(repository.finish(entry.id, 250))
            assertEquals(240L, repository.getForTask("task-1").single().endedAt)

            repository.delete(entry.id)
            assertEquals(emptyList(), repository.getAll())
        } finally {
            databaseManager.close()
        }
    }
}