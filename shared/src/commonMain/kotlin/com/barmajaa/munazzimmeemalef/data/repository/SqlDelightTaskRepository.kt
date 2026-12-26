package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TaskPriority
import com.barmajaa.munazzimmeemalef.domain.model.TaskStatus
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightTaskRepository(
    private val database: AppDatabase,
) : TaskRepository {
    override suspend fun getAll(): List<Task> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectAllTasks().executeAsList().map { row ->
            Task(
                id = row.id,
                title = row.title,
                description = row.description,
                status = TaskStatus.valueOf(row.status),
                priority = TaskPriority.valueOf(row.priority),
                category = row.category,
                companyId = row.companyId,
                taskProjectId = row.taskProjectId,
                dueAt = row.dueAt,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
            )
        }
    }

    override suspend fun findById(id: String): Task? = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectTaskById(id).executeAsOneOrNull()?.let { row ->
            Task(
                id = row.id,
                title = row.title,
                description = row.description,
                status = TaskStatus.valueOf(row.status),
                priority = TaskPriority.valueOf(row.priority),
                category = row.category,
                companyId = row.companyId,
                taskProjectId = row.taskProjectId,
                dueAt = row.dueAt,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
            )
        }
    }

    override suspend fun save(task: Task) {
        withContext(Dispatchers.IO) {
            upsert(task)
        }
    }

    override suspend fun saveAll(tasks: List<Task>) {
        withContext(Dispatchers.IO) {
            database.transaction {
                tasks.forEach(::upsert)
            }
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.deleteTask(id)
        }
    }

    private fun upsert(task: Task) {
        database.appDatabaseQueries.upsertTask(
            task.id,
            task.title,
            task.description,
            task.status.name,
            task.priority.name,
            task.category,
            task.companyId,
            task.taskProjectId,
            task.dueAt,
            task.createdAt,
            task.updatedAt,
        )
    }
}