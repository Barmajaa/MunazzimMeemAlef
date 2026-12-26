package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository

class CreateTaskUseCase(
    private val taskRepository: TaskRepository,
    private val companyRepository: CompanyRepository,
) {
    suspend operator fun invoke(task: Task): Task {
        if (taskRepository.findById(task.id) != null) {
            throw DomainException.EntityAlreadyExists("Task", task.id)
        }
        task.companyId?.let { companyId ->
            if (companyRepository.findById(companyId) == null) {
                throw DomainException.EntityNotFound("Company", companyId)
            }
        }
        taskRepository.save(task)
        return task
    }
}

class CreateTasksUseCase(
    private val taskRepository: TaskRepository,
    private val companyRepository: CompanyRepository,
) {
    suspend operator fun invoke(tasks: List<Task>): List<Task> {
        if (tasks.isEmpty()) return emptyList()
        if (tasks.map(Task::id).distinct().size != tasks.size) {
            throw DomainException.BusinessRuleViolation("Task IDs in a batch must be unique.")
        }
        tasks.forEach { task ->
            if (taskRepository.findById(task.id) != null) {
                throw DomainException.EntityAlreadyExists("Task", task.id)
            }
            task.companyId?.let { companyId ->
                if (companyRepository.findById(companyId) == null) {
                    throw DomainException.EntityNotFound("Company", companyId)
                }
            }
        }
        taskRepository.saveAll(tasks)
        return tasks
    }
}

class UpdateTaskUseCase(
    private val taskRepository: TaskRepository,
    private val companyRepository: CompanyRepository,
) {
    suspend operator fun invoke(task: Task): Task {
        val existing = taskRepository.findById(task.id)
            ?: throw DomainException.EntityNotFound("Task", task.id)
        task.companyId?.let { companyId ->
            if (companyRepository.findById(companyId) == null) {
                throw DomainException.EntityNotFound("Company", companyId)
            }
        }
        val updatedTask = task.copy(
            createdAt = existing.createdAt,
            updatedAt = maxOf(task.updatedAt, existing.updatedAt),
        )
        taskRepository.save(updatedTask)
        return updatedTask
    }
}

class DeleteTaskUseCase(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(id: String) {
        if (taskRepository.findById(id) == null) {
            throw DomainException.EntityNotFound("Task", id)
        }
        taskRepository.delete(id)
    }
}

class GetTasksUseCase(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(): List<Task> = taskRepository.getAll()
}