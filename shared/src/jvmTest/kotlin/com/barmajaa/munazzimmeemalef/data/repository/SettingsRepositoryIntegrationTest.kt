package com.barmajaa.munazzimmeemalef.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.model.ApplicationDataSummary
import kotlinx.coroutines.runBlocking
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SettingsRepositoryIntegrationTest {
    @Test
    fun settingsCanBeSavedUpdatedReadAndDeleted() = runBlocking {
        val databaseManager = createDatabaseManager()
        try {
            val repository = SqlDelightSettingsRepository(databaseManager.database)
            repository.save(AppSetting(key = "theme_mode", value = "Dark", updatedAt = 1))
            repository.save(AppSetting(key = "theme_mode", value = "Light", updatedAt = 2))

            assertEquals(AppSetting(key = "theme_mode", value = "Light", updatedAt = 2), repository.findByKey("theme_mode"))
            assertEquals(listOf(AppSetting(key = "theme_mode", value = "Light", updatedAt = 2)), repository.getAll())

            repository.delete("theme_mode")

            assertNull(repository.findByKey("theme_mode"))
        } finally {
            databaseManager.close()
        }
    }

    @Test
    fun clearingUserDataPreservesApplicationSettings() = runBlocking {
        val databaseManager = createDatabaseManager()
        try {
            val database = databaseManager.database
            val settingsRepository = SqlDelightSettingsRepository(database)
            val dataRepository = SqlDelightApplicationDataRepository(database)
            settingsRepository.save(AppSetting(key = "language", value = "ar", updatedAt = 1))
            database.appDatabaseQueries.insertCompany("company-1", "Acme", null, null, null, 1, 1)
            database.appDatabaseQueries.insertTask(
                "task-1",
                "Plan release",
                null,
                "TODO",
                "HIGH",
                null,
                "company-1",
                null,
                null,
                1,
                1,
            )

            assertEquals(2, dataRepository.getSummary().total)

            dataRepository.clearAll()

            assertEquals(
                ApplicationDataSummary(0, 0, 0, 0, 0, 0),
                dataRepository.getSummary(),
            )
            assertEquals(AppSetting(key = "language", value = "ar", updatedAt = 1), settingsRepository.findByKey("language"))
        } finally {
            databaseManager.close()
        }
    }

    private fun createDatabaseManager(): DatabaseManager {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        return DatabaseManager(driver)
    }
}