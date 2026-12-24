package com.barmajaa.munazzimmeemalef.domain.repository

import com.barmajaa.munazzimmeemalef.domain.model.ApplicationDataSummary

interface ApplicationDataRepository {
    suspend fun getSummary(): ApplicationDataSummary

    suspend fun clearAll()
}