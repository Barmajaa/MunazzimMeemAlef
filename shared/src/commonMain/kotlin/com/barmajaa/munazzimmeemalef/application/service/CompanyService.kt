package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateCompanyUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteCompanyUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.UpdateCompanyUseCase

class CompanyService(
    private val repository: CompanyRepository,
    private val errors: ApplicationErrorHandler,
) {
    private val createCompany = CreateCompanyUseCase(repository)
    private val updateCompany = UpdateCompanyUseCase(repository)
    private val deleteCompany = DeleteCompanyUseCase(repository)

    suspend fun getAll(): List<Company> = errors.execute("CompanyService.getAll") { repository.getAll() }

    suspend fun findById(id: String): Company? = errors.execute("CompanyService.findById") { repository.findById(id) }

    suspend fun create(company: Company): Company = errors.execute("CompanyService.create") { createCompany(company) }

    suspend fun update(company: Company): Company = errors.execute("CompanyService.update") { updateCompany(company) }

    suspend fun delete(id: String) = errors.execute("CompanyService.delete") { deleteCompany(id) }
}