package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.usecase.DashboardData
import com.barmajaa.munazzimmeemalef.domain.usecase.GetDashboardDataUseCase

class DashboardService(
    private val getDashboardData: GetDashboardDataUseCase,
    private val errors: ApplicationErrorHandler,
) {
    suspend fun getData(now: Long, startOfToday: Long): DashboardData =
        errors.execute("DashboardService.getData") {
            getDashboardData(now = now, startOfToday = startOfToday)
        }
}