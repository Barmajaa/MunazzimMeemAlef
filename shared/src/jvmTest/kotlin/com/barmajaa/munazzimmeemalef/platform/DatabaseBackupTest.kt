package com.barmajaa.munazzimmeemalef.platform

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import java.io.File
import java.nio.file.Files
import java.sql.DriverManager
import java.util.Properties
import javax.swing.SwingUtilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DatabaseBackupTest {
    @Test
    fun createsValidBackupAndReplacesExistingFile() = withTemporaryDirectory { directory ->
        val databaseFile = File(directory, "source.db")
        val backupFile = File(directory, "backup.db")
        createDatabase(databaseFile, "Original company")
        backupFile.writeText("outdated backup")

        createDatabaseBackup(databaseFile, backupFile)

        assertEquals("Original company", findCompanyName(backupFile))
    }

    @Test
    fun restoreReplacesDatabaseContentsFromValidatedBackup() = withTemporaryDirectory { directory ->
        val sourceDatabase = File(directory, "source.db")
        val targetDatabase = File(directory, "target.db")
        val backupFile = File(directory, "backup.db")
        createDatabase(sourceDatabase, "Restored company")
        createDatabase(targetDatabase, "Existing company")
        createDatabaseBackup(sourceDatabase, backupFile)

        restoreDatabaseBackupFrom(backupFile, targetDatabase)

        assertEquals("Restored company", findCompanyName(targetDatabase))
    }

    @Test
    fun restoreReplacesTaskProjectsFromValidatedBackup() = withTemporaryDirectory { directory ->
        val sourceDatabase = File(directory, "source.db")
        val targetDatabase = File(directory, "target.db")
        val backupFile = File(directory, "backup.db")
        createDatabase(sourceDatabase, "Restored company")
        createDatabase(targetDatabase, "Existing company")
        insertTaskProject(sourceDatabase, "restored-project", "Restored project", "company-restored-company")
        insertTaskProject(targetDatabase, "existing-project", "Existing project", "company-existing-company")
        createDatabaseBackup(sourceDatabase, backupFile)

        restoreDatabaseBackupFrom(backupFile, targetDatabase)

        assertEquals(listOf("Restored project"), findTaskProjectNames(targetDatabase))
    }

    @Test
    fun restoreRejectsBackupWithBrokenForeignKeyWithoutChangingDatabase() = withTemporaryDirectory { directory ->
        val targetDatabase = File(directory, "target.db")
        val backupFile = File(directory, "backup.db")
        createDatabase(targetDatabase, "Existing company")
        createDatabase(backupFile, "Backup company")
        DriverManager.getConnection(databaseUrl(backupFile)).use { connection ->
            connection.createStatement().use { statement ->
                statement.execute("PRAGMA foreign_keys = OFF")
                statement.executeUpdate(
                    "INSERT INTO task(id, title, status, priority, company_id, created_at, updated_at) " +
                        "VALUES ('task-1', 'Task', 'TODO', 'MEDIUM', 'missing-company', 1, 1)",
                )
            }
        }

        assertFailsWith<IllegalStateException> {
            restoreDatabaseBackupFrom(backupFile, targetDatabase)
        }

        assertEquals("Existing company", findCompanyName(targetDatabase))
    }

    @Test
    fun failedBackupDoesNotDestroyExistingBackup() = withTemporaryDirectory { directory ->
        val missingDatabase = File(directory, "missing.db")
        val backupFile = File(directory, "backup.db").apply { writeText("keep this backup") }

        assertFailsWith<IllegalStateException> {
            createDatabaseBackup(missingDatabase, backupFile)
        }

        assertEquals("keep this backup", backupFile.readText())
    }

    @Test
    fun swingDialogsRunOnTheEventDispatchThread() {
        assertTrue(runOnSwingThread { SwingUtilities.isEventDispatchThread() })
    }

    private fun createDatabase(file: File, companyName: String) {
        val driver = JdbcSqliteDriver(
            url = databaseUrl(file),
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        try {
            AppDatabase(driver).appDatabaseQueries.insertCompany(
                "company-${companyName.lowercase().replace(' ', '-')}",
                companyName,
                null,
                null,
                null,
                1,
                1,
            )
        } finally {
            driver.close()
        }
    }

    private fun findCompanyName(file: File): String = DriverManager.getConnection(databaseUrl(file)).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT name FROM company LIMIT 1").use { result ->
                assertTrue(result.next())
                result.getString(1)
            }
        }
    }

    private fun insertTaskProject(file: File, id: String, name: String, companyId: String) {
        DriverManager.getConnection(databaseUrl(file)).use { connection ->
            connection.prepareStatement(
                "INSERT INTO task_project(id, name, company_id, methodology, created_at, updated_at) " +
                    "VALUES (?, ?, ?, 'KANBAN', 1, 1)",
            ).use { statement ->
                statement.setString(1, id)
                statement.setString(2, name)
                statement.setString(3, companyId)
                statement.executeUpdate()
            }
        }
    }

    private fun findTaskProjectNames(file: File): List<String> = DriverManager.getConnection(databaseUrl(file)).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT name FROM task_project ORDER BY name").use { result ->
                buildList {
                    while (result.next()) add(result.getString(1))
                }
            }
        }
    }

    private fun databaseUrl(file: File): String = "jdbc:sqlite:${file.absolutePath.replace(File.separatorChar, '/')}"

    private fun withTemporaryDirectory(block: (File) -> Unit) {
        val directory = Files.createTempDirectory("munazzim's-backup-test-").toFile()
        try {
            block(directory)
        } finally {
            directory.deleteRecursively()
        }
    }
}