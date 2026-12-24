package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.model.IdeaStatus
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightIdeaRepository(
    private val database: AppDatabase,
) : IdeaRepository {
    override suspend fun getAll(): List<Idea> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectAllIdeas().executeAsList().map { row ->
            Idea(
                id = row.id,
                title = row.title,
                description = row.description,
                status = IdeaStatus.valueOf(row.status),
                category = row.category,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
            )
        }
    }

    override suspend fun findById(id: String): Idea? = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectIdeaById(id).executeAsOneOrNull()?.let { row ->
            Idea(
                id = row.id,
                title = row.title,
                description = row.description,
                status = IdeaStatus.valueOf(row.status),
                category = row.category,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
            )
        }
    }

    override suspend fun save(idea: Idea) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.upsertIdea(
                idea.id,
                idea.title,
                idea.description,
                idea.status.name,
                idea.category,
                idea.createdAt,
                idea.updatedAt,
            )
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.deleteIdea(id)
        }
    }
}