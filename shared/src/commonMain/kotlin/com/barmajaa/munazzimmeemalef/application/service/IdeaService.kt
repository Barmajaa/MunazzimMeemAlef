package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateIdeaUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteIdeaUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.UpdateIdeaUseCase

class IdeaService(
    private val repository: IdeaRepository,
    private val errors: ApplicationErrorHandler,
) {
    private val createIdea = CreateIdeaUseCase(repository)
    private val updateIdea = UpdateIdeaUseCase(repository)
    private val deleteIdea = DeleteIdeaUseCase(repository)

    suspend fun getAll(): List<Idea> = errors.execute("IdeaService.getAll") { repository.getAll() }

    suspend fun findById(id: String): Idea? = errors.execute("IdeaService.findById") { repository.findById(id) }

    suspend fun create(idea: Idea): Idea = errors.execute("IdeaService.create") { createIdea(idea) }

    suspend fun update(idea: Idea): Idea = errors.execute("IdeaService.update") { updateIdea(idea) }

    suspend fun delete(id: String) = errors.execute("IdeaService.delete") { deleteIdea(id) }
}