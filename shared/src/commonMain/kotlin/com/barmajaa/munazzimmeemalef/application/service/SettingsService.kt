package com.barmajaa.munazzimmeemalef.application.service

import com.barmajaa.munazzimmeemalef.application.error.ApplicationErrorHandler
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.model.ApplicationDataSummary
import com.barmajaa.munazzimmeemalef.domain.repository.ApplicationDataRepository
import com.barmajaa.munazzimmeemalef.domain.repository.SettingsRepository

class SettingsService(
    private val repository: SettingsRepository,
    private val applicationDataRepository: ApplicationDataRepository,
    private val errors: ApplicationErrorHandler,
) {
    suspend fun getAll(): List<AppSetting> = errors.execute("SettingsService.getAll") { repository.getAll() }

    suspend fun findByKey(key: String): AppSetting? =
        errors.execute("SettingsService.findByKey") { repository.findByKey(key) }

    suspend fun save(setting: AppSetting) = errors.execute("SettingsService.save") { repository.save(setting) }

    suspend fun delete(key: String) = errors.execute("SettingsService.delete") { repository.delete(key) }

    suspend fun getDataSummary(): ApplicationDataSummary =
        errors.execute("SettingsService.getDataSummary") { applicationDataRepository.getSummary() }

    suspend fun clearUserData() = errors.execute("SettingsService.clearUserData") {
        applicationDataRepository.clearAll()
    }
}