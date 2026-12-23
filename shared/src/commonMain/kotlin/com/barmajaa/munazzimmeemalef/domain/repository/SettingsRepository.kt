package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.AppSetting

interface SettingsRepository {
    suspend fun getAll(): List<AppSetting>

    suspend fun findByKey(key: String): AppSetting?

    suspend fun save(setting: AppSetting)

    suspend fun delete(key: String)
}