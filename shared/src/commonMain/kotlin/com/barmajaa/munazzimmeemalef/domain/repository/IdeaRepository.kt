package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.Idea

interface IdeaRepository {
    suspend fun getAll(): List<Idea>

    suspend fun findById(id: String): Idea?

    suspend fun save(idea: Idea)

    suspend fun delete(id: String)
}