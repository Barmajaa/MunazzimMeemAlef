package com.barmajaa.munazzimmeemalef.data.database

import app.cash.sqldelight.db.SqlDriver

expect fun createDatabaseDriver(): SqlDriver

class DatabaseManager(
    private val driver: SqlDriver = createDatabaseDriver(),
) {
    val database = AppDatabase(driver)

    fun close() {
        driver.close()
    }
}