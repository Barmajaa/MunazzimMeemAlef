package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskProjectRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateTaskUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.CreateTasksUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteTaskUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.UpdateTaskUseCase

class TaskService(
    private val repository: TaskRepository,
    companyRepository: CompanyRepository,
    private val taskProjectRepository: TaskProjectRepository,
    private val errors: ApplicationErrorHandler,
) {
    private val createTask = CreateTaskUseCase(repository, companyRepository)
    private val createTasks = CreateTasksUseCase(repository, companyRepository)
    private val updateTask = UpdateTaskUseCase(repository, companyRepository)
    private val deleteTask = DeleteTaskUseCase(repository)

    suspend fun getAll(): List<Task> = errors.execute("TaskService.getAll") { repository.getAll() }

    suspend fun findById(id: String): Task? = errors.execute("TaskService.findById") { repository.findById(id) }

    suspend fun create(task: Task): Task = errors.execute("TaskService.create") {
        ensureTaskProjectExists(task)
        createTask(task)
    }

    suspend fun createAll(tasks: List<Task>): List<Task> = errors.execute("TaskService.createAll") {
        for (task in tasks) {
            ensureTaskProjectExists(task)
        }
        createTasks(tasks)
    }

    suspend fun update(task: Task): Task = errors.execute("TaskService.update") {
        ensureTaskProjectExists(task)
        updateTask(task)
    }

    suspend fun delete(id: String) = errors.execute("TaskService.delete") { deleteTask(id) }

    private suspend fun ensureTaskProjectExists(task: Task) {
        val taskProjectId = task.taskProjectId ?: return
        if (taskProjectRepository.findById(taskProjectId) == null) {
            throw DomainException.EntityNotFound("TaskProject", taskProjectId)
        }
    }
}