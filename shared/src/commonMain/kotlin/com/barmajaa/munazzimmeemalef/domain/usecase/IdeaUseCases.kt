package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.Idea
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository

class CreateIdeaUseCase(
    private val ideaRepository: IdeaRepository,
) {
    suspend operator fun invoke(idea: Idea): Idea {
        if (ideaRepository.findById(idea.id) != null) {
            throw DomainException.EntityAlreadyExists("Idea", idea.id)
        }
        ideaRepository.save(idea)
        return idea
    }
}

class UpdateIdeaUseCase(
    private val ideaRepository: IdeaRepository,
) {
    suspend operator fun invoke(idea: Idea): Idea {
        val existing = ideaRepository.findById(idea.id)
            ?: throw DomainException.EntityNotFound("Idea", idea.id)
        val updatedIdea = idea.copy(
            createdAt = existing.createdAt,
            updatedAt = maxOf(idea.updatedAt, existing.updatedAt),
        )
        ideaRepository.save(updatedIdea)
        return updatedIdea
    }
}

class DeleteIdeaUseCase(
    private val ideaRepository: IdeaRepository,
) {
    suspend operator fun invoke(id: String) {
        if (ideaRepository.findById(id) == null) {
            throw DomainException.EntityNotFound("Idea", id)
        }
        ideaRepository.delete(id)
    }
}