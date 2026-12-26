package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.Task

interface TaskRepository {
    suspend fun getAll(): List<Task>

    suspend fun findById(id: String): Task?

    suspend fun save(task: Task)

    suspend fun saveAll(tasks: List<Task>) {
        tasks.forEach { save(it) }
    }

    suspend fun delete(id: String)
}