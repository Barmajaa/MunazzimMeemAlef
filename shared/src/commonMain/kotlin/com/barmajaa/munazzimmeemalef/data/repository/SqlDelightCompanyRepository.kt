package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightCompanyRepository(
    private val database: AppDatabase,
) : CompanyRepository {
    override suspend fun getAll(): List<Company> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectAllCompanies().executeAsList().map { row ->
            Company(
                id = row.id,
                name = row.name,
                website = row.website,
                industry = row.industry,
                notes = row.notes,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
            )
        }
    }

    override suspend fun findById(id: String): Company? = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectCompanyById(id).executeAsOneOrNull()?.let { row ->
            Company(
                id = row.id,
                name = row.name,
                website = row.website,
                industry = row.industry,
                notes = row.notes,
                createdAt = row.createdAt,
                updatedAt = row.updatedAt,
            )
        }
    }

    override suspend fun save(company: Company) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.upsertCompany(
                company.id,
                company.name,
                company.website,
                company.industry,
                company.notes,
                company.createdAt,
                company.updatedAt,
            )
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.deleteCompany(id)
        }
    }
}