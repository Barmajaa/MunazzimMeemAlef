package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.Job

interface JobRepository {
    suspend fun getAll(): List<Job>

    suspend fun findById(id: String): Job?

    suspend fun save(job: Job)

    suspend fun delete(id: String)
}