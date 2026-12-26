package com.barmajaa.munazzimmeemalef.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class TaskManagementMethodologyTest {
    @Test
    fun storedValuesResolveToEverySupportedMethodology() {
        TaskManagementMethodology.entries.forEach { methodology ->
            assertEquals(methodology, TaskManagementMethodology.fromValue(methodology.name))
        }
    }

    @Test
    fun missingOrUnknownValueDefaultsToKanban() {
        assertEquals(TaskManagementMethodology.KANBAN, TaskManagementMethodology.fromValue(null))
        assertEquals(TaskManagementMethodology.KANBAN, TaskManagementMethodology.fromValue("unsupported"))
    }
}