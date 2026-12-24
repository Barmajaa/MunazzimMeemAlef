package com.barmajaa.munazzimmeemalef.data.repository

import com.barmajaa.munazzimmeemalef.data.database.AppDatabase
import com.barmajaa.munazzimmeemalef.domain.model.AppSetting
import com.barmajaa.munazzimmeemalef.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SqlDelightSettingsRepository(
    private val database: AppDatabase,
) : SettingsRepository {
    override suspend fun getAll(): List<AppSetting> = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectAllSettings().executeAsList().map { row ->
            AppSetting(key = row.key, value = row.value_, updatedAt = row.updatedAt)
        }
    }

    override suspend fun findByKey(key: String): AppSetting? = withContext(Dispatchers.IO) {
        database.appDatabaseQueries.selectSettingByKey(key).executeAsOneOrNull()?.let { row ->
            AppSetting(key = row.key, value = row.value_, updatedAt = row.updatedAt)
        }
    }

    override suspend fun save(setting: AppSetting) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.upsertSetting(setting.key, setting.value, setting.updatedAt)
        }
    }

    override suspend fun delete(key: String) {
        withContext(Dispatchers.IO) {
            database.appDatabaseQueries.deleteSetting(key)
        }
    }
}