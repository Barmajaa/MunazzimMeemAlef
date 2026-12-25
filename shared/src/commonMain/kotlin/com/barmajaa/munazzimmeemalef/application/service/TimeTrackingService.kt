package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteTimeEntryUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.GetTimeEntriesUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.SaveTimeEntryUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.StartTimeTrackingUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.StopTimeTrackingUseCase

class TimeTrackingService(
    taskRepository: TaskRepository,
    private val repository: TimeEntryRepository,
    private val errors: ApplicationErrorHandler,
) {
    private val getTimeEntries = GetTimeEntriesUseCase(repository)
    private val startTracking = StartTimeTrackingUseCase(taskRepository, repository)
    private val saveTimeEntry = SaveTimeEntryUseCase(taskRepository, repository)
    private val stopTracking = StopTimeTrackingUseCase(repository)
    private val deleteTimeEntry = DeleteTimeEntryUseCase(repository)

    suspend fun getAll(): List<TimeEntry> = errors.execute("TimeTrackingService.getAll") { getTimeEntries() }

    suspend fun getForTask(taskId: String): List<TimeEntry> =
        errors.execute("TimeTrackingService.getForTask") { getTimeEntries(taskId) }

    suspend fun start(entry: TimeEntry): TimeEntry = errors.execute("TimeTrackingService.start") { startTracking(entry) }

    suspend fun save(entry: TimeEntry): TimeEntry = errors.execute("TimeTrackingService.save") { saveTimeEntry(entry) }

    suspend fun stop(id: String, endedAt: Long): Boolean =
        errors.execute("TimeTrackingService.stop") { stopTracking(id, endedAt) }

    suspend fun delete(id: String) = errors.execute("TimeTrackingService.delete") { deleteTimeEntry(id) }
}