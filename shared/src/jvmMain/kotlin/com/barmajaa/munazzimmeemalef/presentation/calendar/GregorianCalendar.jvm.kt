package com.barmajaa.munazzimmeemalef.presentation.calendar

import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DecimalStyle
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

private val localZone: ZoneId
    get() = ZoneId.systemDefault()

private val dateTimeInputFormatter = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
    .withDecimalStyle(DecimalStyle.STANDARD)
    .withResolverStyle(ResolverStyle.STRICT)

internal actual fun gregorianDateTimeForTimestamp(timestamp: Long): GregorianDateTime {
    val dateTime = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(timestamp), localZone)
    return GregorianDateTime(
        date = GregorianDate(dateTime.year, dateTime.monthValue, dateTime.dayOfMonth),
        hour = dateTime.hour,
        minute = dateTime.minute,
    )
}

internal actual fun timestampForGregorianDate(year: Int, month: Int, day: Int): Long? = try {
    LocalDate.of(year, month, day).atStartOfDay(localZone).toInstant().toEpochMilli()
} catch (_: DateTimeException) {
    null
}

internal actual fun timestampForGregorianDateTime(value: String): Long? = try {
    val normalizedValue = value.trim().map { char ->
        when (char) {
            in '٠'..'٩' -> '0' + (char - '٠')
            in '۰'..'۹' -> '0' + (char - '۰')
            else -> char
        }
    }.joinToString("")
    LocalDateTime.parse(normalizedValue, dateTimeInputFormatter).atZone(localZone).toInstant().toEpochMilli()
} catch (_: DateTimeException) {
    null
}

internal actual fun formatGregorianDateTimeInput(timestamp: Long, isEnglish: Boolean): String {
    val dateTime = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(timestamp), localZone)
    val formatted = dateTime.format(dateTimeInputFormatter)
    return if (isEnglish) {
        formatted
    } else {
        formatted.map { char ->
            if (char in '0'..'9') '٠' + (char - '0') else char
        }.joinToString("")
    }
}

internal actual fun gregorianDaysInMonth(year: Int, month: Int): Int = try {
    LocalDate.of(year, month, 1).lengthOfMonth()
} catch (_: DateTimeException) {
    0
}

internal actual fun gregorianDayOfWeek(year: Int, month: Int, day: Int): Int = try {
    LocalDate.of(year, month, day).dayOfWeek.value % 7
} catch (_: DateTimeException) {
    -1
}

internal actual fun shiftGregorianDate(date: GregorianDate, days: Int): GregorianDate? = try {
    LocalDate.of(date.year, date.month, date.day).plusDays(days.toLong()).let {
        GregorianDate(it.year, it.monthValue, it.dayOfMonth)
    }
} catch (_: DateTimeException) {
    null
}