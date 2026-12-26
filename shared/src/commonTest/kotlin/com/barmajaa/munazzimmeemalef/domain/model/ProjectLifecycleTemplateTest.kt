package com.barmajaa.munazzimmeemalef.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProjectLifecycleTemplateTest {
    @Test
    fun phasesAreUniqueLocalizedAndWithinTaskFieldLimits() {
        val phases = ProjectLifecycleTemplate.phases

        assertEquals(26, phases.size)
        assertEquals(phases.size, phases.map(ProjectLifecyclePhase::id).distinct().size)
        assertTrue(phases.all { it.titleArabic.isNotBlank() && it.titleArabic.length <= 120 })
        assertTrue(phases.all { it.titleEnglish.isNotBlank() && it.titleEnglish.length <= 120 })
        assertTrue(phases.all { phase ->
            phase.tasks.isNotEmpty() && phase.tasks.all { task ->
                task.titleArabic.isNotBlank() && task.titleArabic.length <= 200 &&
                    task.titleEnglish.isNotBlank() && task.titleEnglish.length <= 200
            }
        })
    }

    @Test
    fun recommendedPhasesAreValidAndDoNotIncludeEveryOptionalPhase() {
        val phaseIds = ProjectLifecycleTemplate.phases.map(ProjectLifecyclePhase::id).toSet()

        assertTrue(ProjectLifecycleTemplate.recommendedPhaseIds.isNotEmpty())
        assertTrue(ProjectLifecycleTemplate.recommendedPhaseIds.all { it in phaseIds })
        assertFalse(ProjectLifecycleTemplate.recommendedPhaseIds.contains("ux"))
        assertTrue(ProjectLifecycleTemplate.recommendedPhaseIds.size < phaseIds.size)
    }
}