package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateTaskUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteTaskUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.UpdateTaskUseCase

class TaskService(
    private val repository: TaskRepository,
    companyRepository: CompanyRepository,
    private val errors: ApplicationErrorHandler,
) {
    private val createTask = CreateTaskUseCase(repository, companyRepository)
    private val updateTask = UpdateTaskUseCase(repository, companyRepository)
    private val deleteTask = DeleteTaskUseCase(repository)

    suspend fun getAll(): List<Task> = errors.execute("TaskService.getAll") { repository.getAll() }

    suspend fun findById(id: String): Task? = errors.execute("TaskService.findById") { repository.findById(id) }

    suspend fun create(task: Task): Task = errors.execute("TaskService.create") { createTask(task) }

    suspend fun update(task: Task): Task = errors.execute("TaskService.update") { updateTask(task) }

    suspend fun delete(id: String) = errors.execute("TaskService.delete") { deleteTask(id) }
}