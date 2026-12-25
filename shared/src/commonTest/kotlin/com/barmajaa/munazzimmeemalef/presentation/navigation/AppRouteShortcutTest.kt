package com.barmajaa.munazzimmeemalef.presentation.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppRouteShortcutTest {
    @Test
    fun shortcutNumbersSelectTheirRoutes() {
        assertEquals(
            listOf(
                AppRoute.Home,
                AppRoute.Search,
                AppRoute.Tasks,
                AppRoute.Ideas,
                AppRoute.Jobs,
                AppRoute.Calendar,
                AppRoute.TimeManagement,
                AppRoute.Notifications,
                AppRoute.Settings,
            ),
            (1..9).mapNotNull(AppRoute::fromShortcutNumber),
        )
    }

    @Test
    fun unsupportedShortcutNumbersDoNotSelectARoute() {
        assertNull(AppRoute.fromShortcutNumber(0))
        assertNull(AppRoute.fromShortcutNumber(10))
    }
}