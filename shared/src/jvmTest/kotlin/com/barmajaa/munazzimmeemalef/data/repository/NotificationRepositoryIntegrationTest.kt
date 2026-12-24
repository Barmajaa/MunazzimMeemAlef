package com.barmajaa.munazzimmeemalef.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.domain.model.Notification
import kotlinx.coroutines.runBlocking
import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationRepositoryIntegrationTest {
    @Test
    fun notificationsCanBeSavedListedMarkedReadAndDeleted() = runBlocking {
        val driver = JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties().apply { setProperty("foreign_keys", "true") },
            schema = AppDatabase.Schema,
        )
        val databaseManager = DatabaseManager(driver)
        try {
            val repository = SqlDelightNotificationRepository(databaseManager.database)
            val earlier = Notification(id = "notification-1", title = "Task due", message = "Review the task", createdAt = 10)
            val later = Notification(id = "notification-2", title = "New idea", message = "Capture the idea", createdAt = 20)

            repository.save(earlier)
            repository.save(later)
            assertEquals(listOf(later, earlier), repository.getAll())
            assertEquals(listOf(later, earlier), repository.getUnread())

            assertTrue(repository.markAsRead(earlier.id, 15))
            assertFalse(repository.markAsRead(earlier.id, 16))
            assertFalse(repository.markAsRead("missing", 16))
            assertEquals(listOf(later), repository.getUnread())
            assertEquals(listOf(later, earlier.copy(readAt = 15)), repository.getAll())

            repository.delete(later.id)
            assertEquals(listOf(earlier.copy(readAt = 15)), repository.getAll())
        } finally {
            databaseManager.close()
        }
    }
}