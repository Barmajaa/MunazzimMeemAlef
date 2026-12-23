package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.Company

interface CompanyRepository {
    suspend fun getAll(): List<Company>

    suspend fun findById(id: String): Company?

    suspend fun save(company: Company)

    suspend fun delete(id: String)
}