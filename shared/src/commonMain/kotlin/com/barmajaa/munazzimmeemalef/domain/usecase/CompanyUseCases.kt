package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.Company
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository

class CreateCompanyUseCase(
    private val companyRepository: CompanyRepository,
) {
    suspend operator fun invoke(company: Company): Company {
        if (companyRepository.findById(company.id) != null) {
            throw DomainException.EntityAlreadyExists("Company", company.id)
        }
        ensureNameIsUnique(company)
        companyRepository.save(company)
        return company
    }

    private suspend fun ensureNameIsUnique(company: Company) {
        val duplicate = companyRepository.getAll().firstOrNull {
            it.name.trim().equals(company.name.trim(), ignoreCase = true)
        }
        if (duplicate != null) {
            throw DomainException.BusinessRuleViolation("A company with this name already exists.")
        }
    }
}

class UpdateCompanyUseCase(
    private val companyRepository: CompanyRepository,
) {
    suspend operator fun invoke(company: Company): Company {
        val existing = companyRepository.findById(company.id)
            ?: throw DomainException.EntityNotFound("Company", company.id)
        val duplicate = companyRepository.getAll().firstOrNull {
            it.id != company.id && it.name.trim().equals(company.name.trim(), ignoreCase = true)
        }
        if (duplicate != null) {
            throw DomainException.BusinessRuleViolation("A company with this name already exists.")
        }
        val updatedCompany = company.copy(
            createdAt = existing.createdAt,
            updatedAt = maxOf(company.updatedAt, existing.updatedAt),
        )
        companyRepository.save(updatedCompany)
        return updatedCompany
    }
}

class DeleteCompanyUseCase(
    private val companyRepository: CompanyRepository,
) {
    suspend operator fun invoke(id: String) {
        if (companyRepository.findById(id) == null) {
            throw DomainException.EntityNotFound("Company", id)
        }
        companyRepository.delete(id)
    }
}