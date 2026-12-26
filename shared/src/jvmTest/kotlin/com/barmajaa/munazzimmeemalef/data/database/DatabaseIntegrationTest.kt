package com.barmajaa.munazzimmeemalef.data.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DatabaseIntegrationTest {
    @Test
    fun schemaInitializesAndEnforcesRelations() {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        try {
            val database = databaseManager.database
            assertEquals(emptyList(), database.appDatabaseQueries.selectAllCompanies().executeAsList())
            assertEquals(emptyList(), database.appDatabaseQueries.selectAllTasks().executeAsList())

            assertFailsWith<Exception> {
                database.appDatabaseQueries.insertTask(
                    "orphan-task",
                    "Orphan",
                    null,
                    "TODO",
                    "MEDIUM",
                    null,
                    "missing-company",
                    null,
                    null,
                    1,
                    1,
                )
            }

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
            database.appDatabaseQueries.insertTimeEntry("entry-1", "task-1", 10, null, null, 10)

            assertEquals(1, database.appDatabaseQueries.selectAllTasks().executeAsList().size)
            assertEquals(1, database.appDatabaseQueries.selectTimeEntriesForTask("task-1").executeAsList().size)

            database.appDatabaseQueries.deleteTask("task-1")

            assertEquals(emptyList(), database.appDatabaseQueries.selectTimeEntriesForTask("task-1").executeAsList())
        } finally {
            databaseManager.close()
        }
    }

    @Test
    fun databaseTransactionRollsBackChangesWhenAnOperationFails() {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        try {
            val database = databaseManager.database
            database.appDatabaseQueries.insertCompany("company-1", "Acme", null, null, null, 1, 1)

            assertFailsWith<IllegalStateException> {
                database.transaction {
                    database.appDatabaseQueries.deleteCompany("company-1")
                    error("Force the transaction to roll back")
                }
            }

            assertEquals("Acme", database.appDatabaseQueries.selectCompanyById("company-1").executeAsOne().name)
        } finally {
            databaseManager.close()
        }
    }
}