package com.barmajaa.munazzimmeemalef.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus
import kotlinx.coroutines.runBlocking
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IdeaRepositoryIntegrationTest {
    @Test
    fun ideasCanBeCreatedUpdatedQueriedAndDeleted() = runBlocking {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        try {
            val repository = SqlDelightIdeaRepository(databaseManager.database)
            val idea = Idea(
                id = "idea-1",
                title = "Start a reading club",
                description = "Invite people to discuss a book each month",
                status = IdeaStatus.EXPLORING,
                category = "Community",
                createdAt = 10,
                updatedAt = 20,
            )

            repository.save(idea)
            assertEquals(idea, repository.findById(idea.id))
            assertEquals(listOf(idea), repository.getAll())

            val updatedIdea = idea.copy(
                title = "Host a monthly reading club",
                status = IdeaStatus.ACTIONABLE,
                updatedAt = 30,
            )
            repository.save(updatedIdea)
            assertEquals(updatedIdea, repository.findById(idea.id))
            assertEquals(listOf(updatedIdea), repository.getAll())

            repository.delete(idea.id)
            assertNull(repository.findById(idea.id))
            assertEquals(emptyList(), repository.getAll())
        } finally {
            databaseManager.close()
        }
    }
}