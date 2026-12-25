package com.barmajaa.munazzimmeemalef.domain.usecase

import com.barmajaa.munazzimmeemalef.domain.error.DomainException
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TimeTrackingUseCasesTest {
    @Test
    fun startingTrackingRequiresAnExistingTaskAnOpenEntryAndUniqueId() = runBlocking {
        val tasks = TimeTrackingTaskRepository()
        val entries = TimeTrackingEntryRepository()
        val start = StartTimeTrackingUseCase(tasks, entries)
        val entry = entry()

        assertIs<DomainException.EntityNotFound>(captureException { start(entry) })
        tasks.save(task())
        assertIs<DomainException.BusinessRuleViolation>(captureException { start(entry.copy(endedAt = 20)) })
        assertEquals(entry, start(entry))
        assertIs<DomainException.EntityAlreadyExists>(captureException { start(entry) })
        assertEquals(listOf(entry), entries.getAll())
    }

    @Test
    fun stoppingTrackingHandlesMissingCompletedAndBoundaryTimes() = runBlocking {
        val tasks = TimeTrackingTaskRepository()
        val entries = TimeTrackingEntryRepository()
        val start = StartTimeTrackingUseCase(tasks, entries)
        val stop = StopTimeTrackingUseCase(entries)
        tasks.save(task())

        assertFalse(stop("missing", endedAt = 10))
        start(entry(startedAt = 10))
        assertIs<DomainException.BusinessRuleViolation>(captureException { stop("entry-1", endedAt = 9) })
        assertTrue(stop("entry-1", endedAt = 10))
        assertFalse(stop("entry-1", endedAt = 11))
        assertEquals(10L, entries.getAll().single().endedAt)
    }

    @Test
    fun manualEntriesValidateTasksPreserveCreationTimeAndSupportListingAndDeletion() = runBlocking {
        val tasks = TimeTrackingTaskRepository()
        val entries = TimeTrackingEntryRepository()
        val save = SaveTimeEntryUseCase(tasks, entries)
        val get = GetTimeEntriesUseCase(entries)
        val delete = DeleteTimeEntryUseCase(entries)
        val firstEntry = entry()

        assertIs<DomainException.EntityNotFound>(captureException { save(firstEntry) })
        tasks.save(task())
        assertEquals(firstEntry, save(firstEntry))

        val update = firstEntry.copy(endedAt = 20, note = "Manual edit", createdAt = 5)
        val savedUpdate = save(update)
        assertEquals(100L, savedUpdate.createdAt)
        assertEquals("Manual edit", savedUpdate.note)
        assertEquals(listOf(savedUpdate), get())
        assertEquals(listOf(savedUpdate), get(taskId = "task-1"))
        assertTrue(get(taskId = "another-task").isEmpty())

        delete(firstEntry.id)
        assertTrue(get().isEmpty())
        assertIs<DomainException.EntityNotFound>(captureException { delete(firstEntry.id) })
        Unit
    }

    private suspend fun captureException(block: suspend () -> Any?): Throwable? = try {
        block()
        null
    } catch (exception: Throwable) {
        exception
    }

    private fun task() = Task(id = "task-1", title = "Track work", createdAt = 0, updatedAt = 0)

    private fun entry(startedAt: Long = 10) = TimeEntry(
        id = "entry-1",
        taskId = "task-1",
        startedAt = startedAt,
        createdAt = 100,
    )
}

private class TimeTrackingTaskRepository : TaskRepository {
    private val values = linkedMapOf<String, Task>()

    override suspend fun getAll(): List<Task> = values.values.toList()
    override suspend fun findById(id: String): Task? = values[id]
    override suspend fun save(task: Task) {
        values[task.id] = task
    }
    override suspend fun delete(id: String) {
        values.remove(id)
    }
}

private class TimeTrackingEntryRepository : TimeEntryRepository {
    private val values = linkedMapOf<String, TimeEntry>()

    override suspend fun getAll(): List<TimeEntry> = values.values.toList()
    override suspend fun getForTask(taskId: String): List<TimeEntry> = values.values.filter { it.taskId == taskId }
    override suspend fun save(timeEntry: TimeEntry) {
        values[timeEntry.id] = timeEntry
    }
    override suspend fun finish(id: String, endedAt: Long): Boolean {
        val entry = values[id] ?: return false
        if (entry.endedAt != null || endedAt < entry.startedAt) return false
        values[id] = entry.copy(endedAt = endedAt)
        return true
    }
    override suspend fun delete(id: String) {
        values.remove(id)
    }
}