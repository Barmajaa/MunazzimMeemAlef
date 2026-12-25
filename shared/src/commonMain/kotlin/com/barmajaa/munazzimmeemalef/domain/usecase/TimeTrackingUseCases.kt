package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository

class StartTimeTrackingUseCase(
    private val taskRepository: TaskRepository,
    private val timeEntryRepository: TimeEntryRepository,
) {
    suspend operator fun invoke(entry: TimeEntry): TimeEntry {
        if (entry.endedAt != null) {
            throw DomainException.BusinessRuleViolation("A tracking session must start without an end time.")
        }
        if (taskRepository.findById(entry.taskId) == null) {
            throw DomainException.EntityNotFound("Task", entry.taskId)
        }
        if (timeEntryRepository.getAll().any { it.id == entry.id }) {
            throw DomainException.EntityAlreadyExists("Time entry", entry.id)
        }
        timeEntryRepository.save(entry)
        return entry
    }
}

class SaveTimeEntryUseCase(
    private val taskRepository: TaskRepository,
    private val timeEntryRepository: TimeEntryRepository,
) {
    suspend operator fun invoke(entry: TimeEntry): TimeEntry {
        if (taskRepository.findById(entry.taskId) == null) {
            throw DomainException.EntityNotFound("Task", entry.taskId)
        }
        val existing = timeEntryRepository.getAll().firstOrNull { it.id == entry.id }
        val savedEntry = if (existing == null) {
            entry
        } else {
            entry.copy(createdAt = existing.createdAt)
        }
        timeEntryRepository.save(savedEntry)
        return savedEntry
    }
}

class StopTimeTrackingUseCase(
    private val timeEntryRepository: TimeEntryRepository,
) {
    suspend operator fun invoke(id: String, endedAt: Long): Boolean {
        val entry = timeEntryRepository.getAll().firstOrNull { it.id == id } ?: return false
        if (entry.endedAt != null) return false
        if (endedAt < entry.startedAt) {
            throw DomainException.BusinessRuleViolation("A time entry cannot end before it starts.")
        }
        return timeEntryRepository.finish(id, endedAt)
    }
}

class GetTimeEntriesUseCase(
    private val timeEntryRepository: TimeEntryRepository,
) {
    suspend operator fun invoke(taskId: String? = null): List<TimeEntry> =
        if (taskId == null) timeEntryRepository.getAll() else timeEntryRepository.getForTask(taskId)
}

class DeleteTimeEntryUseCase(
    private val timeEntryRepository: TimeEntryRepository,
) {
    suspend operator fun invoke(id: String) {
        if (timeEntryRepository.getAll().none { it.id == id }) {
            throw DomainException.EntityNotFound("Time entry", id)
        }
        timeEntryRepository.delete(id)
    }
}