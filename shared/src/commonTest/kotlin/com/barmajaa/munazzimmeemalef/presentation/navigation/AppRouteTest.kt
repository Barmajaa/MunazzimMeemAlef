package com.barmajaa.munazzimmeemalef.presentation.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppRouteTest {
    @Test
    fun routesHaveUniquePaths() {
        assertEquals(AppRoute.entries.size, AppRoute.entries.map { it.path }.toSet().size)
    }

    @Test
    fun everyRouteCanBeResolvedFromItsPath() {
        AppRoute.entries.forEach { route ->
            assertEquals(route, AppRoute.fromPath(route.path))
        }
    }

    @Test
    fun unknownPathFallsBackToHome() {
        assertEquals(AppRoute.Home, AppRoute.fromPath("unknown"))
        assertTrue(AppRoute.Home.path.isNotBlank())
    }
}