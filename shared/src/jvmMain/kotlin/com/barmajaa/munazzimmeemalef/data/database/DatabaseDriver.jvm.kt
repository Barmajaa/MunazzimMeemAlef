package com.barmajaa.munazzimmeemalef.data.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import java.util.Properties

private const val DATABASE_DIRECTORY_NAME = "MunazzimMeemAlef"
private const val DATABASE_FILE_NAME = "munazzim.db"

actual fun createDatabaseDriver(): SqlDriver {
    val databaseFile = applicationDatabaseFile()
    val directory = databaseFile.parentFile
    check(directory.isDirectory || directory.mkdirs()) {
        "Could not create database directory: ${directory.absolutePath}"
    }
    val databaseUrl = "jdbc:sqlite:${databaseFile.absolutePath.replace(File.separatorChar, '/')}"
    val properties = Properties().apply {
        setProperty("foreign_keys", "true")
    }
    return JdbcSqliteDriver(
        url = databaseUrl,
        properties = properties,
        schema = AppDatabase.Schema,
    )
}

internal fun applicationDatabaseFile(): File {
    val userHome = System.getProperty("user.home")
    val dataDirectory = when {
        System.getProperty("os.name").startsWith("Windows", ignoreCase = true) -> {
            System.getenv("LOCALAPPDATA")?.takeIf(String::isNotBlank)?.let(::File)
                ?: File(userHome, "AppData/Local")
        }

        System.getProperty("os.name").startsWith("Mac", ignoreCase = true) -> {
            File(userHome, "Library/Application Support")
        }

        else -> {
            System.getenv("XDG_DATA_HOME")?.takeIf(String::isNotBlank)?.let(::File)
                ?: File(userHome, ".local/share")
        }
    }
    return File(File(dataDirectory, DATABASE_DIRECTORY_NAME), DATABASE_FILE_NAME)
}