package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.Notification

interface NotificationRepository {
    suspend fun getAll(): List<Notification>

    suspend fun getUnread(): List<Notification>

    suspend fun save(notification: Notification)

    suspend fun markAsRead(id: String, readAt: Long): Boolean

    suspend fun delete(id: String)
}