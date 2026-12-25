package com.barmajaa.munazzimmeemalef.data.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightSettingsRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTaskRepository
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.model.Task
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals

class DatabasePersistenceIntegrationTest {
    @Test
    fun recordsRemainAvailableAfterClosingAndReopeningDatabase() = runBlocking {
        val directory = Files.createTempDirectory("munazzim-persistence-test-").toFile()
        try {
            val databaseFile = File(directory, "database.db")
            val databaseUrl = "jdbc:sqlite:${databaseFile.absolutePath.replace(File.separatorChar, '/')}"
            val properties = Properties().apply { setProperty("foreign_keys", "true") }
            val expectedTask = Task(
                id = "persistent-task",
                title = "Retain this task",
                createdAt = 1,
                updatedAt = 1,
            )
            val expectedSetting = AppSetting(key = "language", value = "ar", updatedAt = 2)

            val firstDatabaseManager = DatabaseManager(
                JdbcSqliteDriver(url = databaseUrl, properties = properties, schema = AppDatabase.Schema),
            )
            try {
                SqlDelightTaskRepository(firstDatabaseManager.database).save(expectedTask)
                SqlDelightSettingsRepository(firstDatabaseManager.database).save(expectedSetting)
            } finally {
                firstDatabaseManager.close()
            }

            val reopenedDatabaseManager = DatabaseManager(
                JdbcSqliteDriver(url = databaseUrl, properties = properties, schema = AppDatabase.Schema),
            )
            try {
                assertEquals(
                    expectedTask,
                    SqlDelightTaskRepository(reopenedDatabaseManager.database).findById(expectedTask.id),
                )
                assertEquals(
                    expectedSetting,
                    SqlDelightSettingsRepository(reopenedDatabaseManager.database).findByKey(expectedSetting.key),
                )
            } finally {
                reopenedDatabaseManager.close()
            }
        } finally {
            directory.deleteRecursively()
        }
    }
}