package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry

interface TimeEntryRepository {
    suspend fun getAll(): List<TimeEntry>

    suspend fun getForTask(taskId: String): List<TimeEntry>

    suspend fun save(timeEntry: TimeEntry)

    suspend fun finish(id: String, endedAt: Long): Boolean

    suspend fun delete(id: String)
}