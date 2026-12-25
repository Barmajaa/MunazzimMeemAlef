package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.Notification
import com.barmajaa.munazzimmeemalef.domain.repository.NotificationRepository

class NotificationService(
    private val repository: NotificationRepository,
    private val errors: ApplicationErrorHandler,
) {
    suspend fun getAll(): List<Notification> = errors.execute("NotificationService.getAll") { repository.getAll() }

    suspend fun getUnread(): List<Notification> = errors.execute("NotificationService.getUnread") { repository.getUnread() }

    suspend fun create(notification: Notification): Notification = errors.execute("NotificationService.create") {
        if (repository.getAll().any { it.id == notification.id }) {
            throw DomainException.EntityAlreadyExists("Notification", notification.id)
        }
        repository.save(notification)
        notification
    }

    suspend fun markAsRead(id: String, readAt: Long): Boolean = errors.execute("NotificationService.markAsRead") {
        val notification = repository.getAll().firstOrNull { it.id == id }
            ?: throw DomainException.EntityNotFound("Notification", id)
        if (readAt < notification.createdAt) {
            throw DomainException.BusinessRuleViolation("A notification cannot be read before it was created.")
        }
        if (notification.readAt != null) return@execute false
        repository.markAsRead(id, readAt)
    }

    suspend fun markAllAsRead(readAt: Long): Int = errors.execute("NotificationService.markAllAsRead") {
        var markedCount = 0
        for (notification in repository.getUnread()) {
            if (repository.markAsRead(notification.id, maxOf(readAt, notification.createdAt))) {
                markedCount++
            }
        }
        markedCount
    }

    suspend fun delete(id: String) = errors.execute("NotificationService.delete") {
        if (repository.getAll().none { it.id == id }) {
            throw DomainException.EntityNotFound("Notification", id)
        }
        repository.delete(id)
    }
}