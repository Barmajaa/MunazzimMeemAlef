package com.barmajaa.munazzimmeemalef.data.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import java.nio.file.Files
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals

class DatabaseMigrationIntegrationTest {
    @Test
    fun migratesVersionOneDatabaseWithoutLosingNotifications() = withTemporaryDirectory { directory ->
        val databaseFile = File(directory, "database.db")
        val versionOneSchema = File("src/commonMain/sqldelight/databases/1.db")
        Files.copy(versionOneSchema.toPath(), databaseFile.toPath())
        val databaseUrl = databaseUrl(databaseFile)

        DriverManager.getConnection(databaseUrl).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    "INSERT INTO notification(id, title, message, created_at, read_at) " +
                        "VALUES ('notification-1', 'Reminder', 'Review the task', 10, NULL)",
                )
                statement.execute("PRAGMA user_version = 1")
            }
        }

        val databaseManager = DatabaseManager(
            JdbcSqliteDriver(url = databaseUrl, schema = AppDatabase.Schema),
        )
        try {
            val notifications = databaseManager.database.appDatabaseQueries.selectAllNotifications().executeAsList()
            assertEquals("notification-1", notifications.single().id)
        } finally {
            databaseManager.close()
        }

        DriverManager.getConnection(databaseUrl).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("PRAGMA user_version").use { result ->
                    result.next()
                    assertEquals(2, result.getInt(1))
                }
                statement.executeQuery(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' " +
                        "AND name = 'notification_read_at_created_at'",
                ).use { result ->
                    result.next()
                    assertEquals(1, result.getInt(1))
                }
            }
        }
    }

    private fun databaseUrl(file: File): String = "jdbc:sqlite:${file.absolutePath.replace(File.separatorChar, '/')}"

    private fun withTemporaryDirectory(block: (File) -> Unit) {
        val directory = Files.createTempDirectory("munazzim-migration-test-").toFile()
        try {
            block(directory)
        } finally {
            directory.deleteRecursively()
        }
    }
}