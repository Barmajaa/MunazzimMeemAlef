package com.barmajaa.munazzimmeemalef.platform

expect suspend fun exportDatabaseBackup(): Boolean

expect suspend fun restoreDatabaseBackup(): Boolean

expect fun setPlatformLocale(languageTag: String)