package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightTimeEntryRepository(
    private val database: AppDatabase,
) : TimeEntryRepository {
    override suspend fun getAll(): List<TimeEntry> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectAllTimeEntries().executeAsList().map { row ->
            TimeEntry(
                id = row.id,
                taskId = row.task_id,
                startedAt = row.started_at,
                endedAt = row.ended_at,
                note = row.note,
                createdAt = row.created_at,
            )
        }
    }

    override suspend fun getForTask(taskId: String): List<TimeEntry> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectTimeEntriesForTask(taskId).executeAsList().map { row ->
            TimeEntry(
                id = row.id,
                taskId = row.task_id,
                startedAt = row.started_at,
                endedAt = row.ended_at,
                note = row.note,
                createdAt = row.created_at,
            )
        }
    }

    override suspend fun save(timeEntry: TimeEntry) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.upsertTimeEntry(
                id = timeEntry.id,
                task_id = timeEntry.taskId,
                started_at = timeEntry.startedAt,
                ended_at = timeEntry.endedAt,
                note = timeEntry.note,
                created_at = timeEntry.createdAt,
            )
        }
    }

    override suspend fun finish(id: String, endedAt: Long): Boolean = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.finishTimeEntry(id = id, ended_at = endedAt)
            .executeAsOneOrNull() != null
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.deleteTimeEntry(id)
        }
    }
}