package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.TaskProject
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskProjectRepository

class TaskProjectService(
    private val repository: TaskProjectRepository,
    private val companyRepository: CompanyRepository,
    private val ideaRepository: IdeaRepository,
    private val errors: ApplicationErrorHandler,
) {
    suspend fun getAll(): List<TaskProject> = errors.execute("TaskProjectService.getAll") { repository.getAll() }

    suspend fun findById(id: String): TaskProject? =
        errors.execute("TaskProjectService.findById") { repository.findById(id) }

    suspend fun create(taskProject: TaskProject): TaskProject = errors.execute("TaskProjectService.create") {
        ensureReferencesExist(taskProject)
        repository.save(taskProject)
        taskProject
    }

    suspend fun update(taskProject: TaskProject): TaskProject = errors.execute("TaskProjectService.update") {
        if (repository.findById(taskProject.id) == null) {
            throw DomainException.EntityNotFound("TaskProject", taskProject.id)
        }
        ensureReferencesExist(taskProject)
        repository.save(taskProject)
        taskProject
    }

    suspend fun delete(id: String) = errors.execute("TaskProjectService.delete") { repository.delete(id) }

    private suspend fun ensureReferencesExist(taskProject: TaskProject) {
        taskProject.companyId?.let { companyId ->
            if (companyRepository.findById(companyId) == null) {
                throw DomainException.EntityNotFound("Company", companyId)
            }
        }
        taskProject.ideaId?.let { ideaId ->
            if (ideaRepository.findById(ideaId) == null) {
                throw DomainException.EntityNotFound("Idea", ideaId)
            }
        }
    }
}