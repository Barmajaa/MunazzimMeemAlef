package com.barmajaa.munazzimmeemalef.application.logging

enum class AppLogLevel {
    TRACE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
}

interface AppLogger {
    fun log(level: AppLogLevel, tag: String, message: String, exception: Throwable? = null)
}

class ConsoleAppLogger : AppLogger {
    override fun log(level: AppLogLevel, tag: String, message: String, exception: Throwable?) {
        val exceptionType = exception?.let { " (${it::class.simpleName ?: "Exception"})" }.orEmpty()
        println("[$level] [$tag] $message$exceptionType")
    }
}