package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.ApplicationDataSummary
import com.barmajaa.munazzimmeemalef.domain.repository.ApplicationDataRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightApplicationDataRepository(
    private val database: AppDatabase,
) : ApplicationDataRepository {
    override suspend fun getSummary(): ApplicationDataSummary = withContext(Dispatchers.IO) {
        val queries = database.appDatabaseQueries
        ApplicationDataSummary(
            companies = queries.countAllCompanies().executeAsOne(),
            tasks = queries.countAllTasks().executeAsOne(),
            ideas = queries.countAllIdeas().executeAsOne(),
            jobs = queries.countAllJobs().executeAsOne(),
            timeEntries = queries.countAllTimeEntries().executeAsOne(),
            notifications = queries.countAllNotifications().executeAsOne(),
        )
    }

    override suspend fun clearAll() {
        withContext(Dispatchers.IO) {
            database.transaction {
                val queries = database.appDatabaseQueries
                queries.deleteAllTimeEntries()
                queries.deleteAllTasks()
                queries.deleteAllTaskProjects()
                queries.deleteAllJobs()
                queries.deleteAllIdeas()
                queries.deleteAllCompanies()
                queries.deleteAllNotifications()
            }
        }
    }
}