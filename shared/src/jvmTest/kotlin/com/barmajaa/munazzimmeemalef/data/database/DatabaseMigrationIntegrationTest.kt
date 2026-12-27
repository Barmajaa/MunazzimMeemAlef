package com.barmajaa.munazzimmeemalef.data.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTaskProjectRepository
import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology
import com.barmajaa.munazzimmeemalef.domain.model.TaskProject
import java.io.File
import java.nio.file.Files
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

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
                statement.executeUpdate(
                    "INSERT INTO task(id, title, status, priority, created_at, updated_at) " +
                        "VALUES ('legacy-task', 'Keep this task', 'TODO', 'MEDIUM', 10, 10)",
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
            val tasks = databaseManager.database.appDatabaseQueries.selectAllTasks().executeAsList()
            assertEquals("legacy-task", tasks.single().id)
            assertEquals(null, tasks.single().taskProjectId)
        } finally {
            databaseManager.close()
        }

        DriverManager.getConnection(databaseUrl).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("PRAGMA user_version").use { result ->
                    result.next()
                    assertEquals(5, result.getInt(1))
                }
                statement.executeQuery(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' AND name IN " +
                        "('task_created_at', 'task_project_name', 'company_name', 'idea_updated_at', " +
                        "'job_updated_at', 'time_entry_started_at')",
                ).use { result ->
                    result.next()
                    assertEquals(6, result.getInt(1))
                }
                statement.executeQuery(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type = 'index' " +
                        "AND name = 'notification_read_at_created_at'",
                ).use { result ->
                    result.next()
                    assertEquals(1, result.getInt(1))
                }
                statement.executeQuery(
                    "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'task_project'",
                ).use { result ->
                    result.next()
                    assertEquals(1, result.getInt(1))
                }
            }
        }
    }

    @Test
    fun migratesVersionThreeTaskProjectsAndRemovesTheGlobalMethodologySetting() = withTemporaryDirectory { directory ->
        val databaseFile = File(directory, "database.db")
        val versionThreeSchema = File("src/commonMain/sqldelight/databases/3.db")
        Files.copy(versionThreeSchema.toPath(), databaseFile.toPath())
        val databaseUrl = databaseUrl(databaseFile)

        DriverManager.getConnection(databaseUrl).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    "INSERT INTO company(id, name, created_at, updated_at) VALUES ('legacy-company', 'Acme', 1, 1)",
                )
                statement.executeUpdate(
                    "INSERT INTO task_project(id, name, company_id, methodology, created_at, updated_at) " +
                        "VALUES ('legacy-project', 'Keep this project', 'legacy-company', 'MOSCOW', 2, 3)",
                )
                statement.executeUpdate(
                    "INSERT INTO app_setting(key, value, updated_at) " +
                        "VALUES ('task_management_methodology', 'KANBAN', 1)",
                )
                statement.execute("PRAGMA user_version = 3")
            }
        }

        val databaseManager = DatabaseManager(
            JdbcSqliteDriver(url = databaseUrl, schema = AppDatabase.Schema),
        )
        try {
            val taskProject = runBlocking {
                SqlDelightTaskProjectRepository(databaseManager.database).findById("legacy-project")
            }
            assertEquals(
                TaskProject(
                    id = "legacy-project",
                    name = "Keep this project",
                    companyId = "legacy-company",
                    methodology = TaskManagementMethodology.MOSCOW,
                    createdAt = 2,
                    updatedAt = 3,
                ),
                taskProject,
            )
        } finally {
            databaseManager.close()
        }

        DriverManager.getConnection(databaseUrl).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("PRAGMA user_version").use { result ->
                    result.next()
                    assertEquals(5, result.getInt(1))
                }
                statement.executeQuery(
                    "SELECT COUNT(*) FROM app_setting WHERE key = 'task_management_methodology'",
                ).use { result ->
                    result.next()
                    assertEquals(0, result.getInt(1))
                }
                statement.executeQuery(
                    "SELECT COUNT(*) FROM pragma_table_info('task_project') WHERE name = 'idea_id'",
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