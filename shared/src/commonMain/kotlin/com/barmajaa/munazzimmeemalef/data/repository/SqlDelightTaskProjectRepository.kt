package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology
import com.barmajaa.munazzimmeemalef.domain.model.TaskProject
import com.barmajaa.munazzimmeemalef.domain.repository.TaskProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightTaskProjectRepository(
    private val database: AppDatabase,
) : TaskProjectRepository {
    override suspend fun getAll(): List<TaskProject> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectAllTaskProjects().executeAsList().map { row ->
            toTaskProject(row.id, row.name, row.companyId, row.ideaId, row.methodology, row.createdAt, row.updatedAt)
        }
    }

    override suspend fun findById(id: String): TaskProject? = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectTaskProjectById(id).executeAsOneOrNull()?.let { row ->
            toTaskProject(row.id, row.name, row.companyId, row.ideaId, row.methodology, row.createdAt, row.updatedAt)
        }
    }

    override suspend fun save(taskProject: TaskProject) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.upsertTaskProject(
                taskProject.id,
                taskProject.name,
                taskProject.companyId,
                taskProject.ideaId,
                taskProject.methodology.name,
                taskProject.createdAt,
                taskProject.updatedAt,
            )
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.deleteTaskProject(id)
        }
    }

    private fun toTaskProject(
        id: String,
        name: String,
        companyId: String?,
        ideaId: String?,
        methodology: String,
        createdAt: Long,
        updatedAt: Long,
    ): TaskProject = TaskProject(
        id = id,
        name = name,
        companyId = companyId,
        ideaId = ideaId,
        methodology = TaskManagementMethodology.fromValue(methodology),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}