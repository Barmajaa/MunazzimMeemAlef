package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.Notification
import com.barmajaa.munazzimmeemalef.domain.repository.NotificationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightNotificationRepository(
    private val database: AppDatabase,
) : NotificationRepository {
    override suspend fun getAll(): List<Notification> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectAllNotifications().executeAsList().map { row ->
            Notification(
                id = row.id,
                title = row.title,
                message = row.message,
                createdAt = row.createdAt,
                readAt = row.readAt,
            )
        }
    }

    override suspend fun getUnread(): List<Notification> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectUnreadNotifications().executeAsList().map { row ->
            Notification(
                id = row.id,
                title = row.title,
                message = row.message,
                createdAt = row.createdAt,
                readAt = row.readAt,
            )
        }
    }

    override suspend fun save(notification: Notification) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.upsertNotification(
                notification.id,
                notification.title,
                notification.message,
                notification.createdAt,
                notification.readAt,
            )
        }
    }

    override suspend fun markAsRead(id: String, readAt: Long): Boolean = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.markNotificationRead(readAt, id).executeAsOneOrNull() != null
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.deleteNotification(id)
        }
    }
}