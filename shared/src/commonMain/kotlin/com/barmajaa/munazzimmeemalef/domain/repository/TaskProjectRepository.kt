package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.TaskProject

interface TaskProjectRepository {
    suspend fun getAll(): List<TaskProject>

    suspend fun findById(id: String): TaskProject?

    suspend fun save(taskProject: TaskProject)

    suspend fun delete(id: String)
}