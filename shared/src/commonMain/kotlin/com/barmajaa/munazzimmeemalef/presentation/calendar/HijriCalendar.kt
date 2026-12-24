package com.barmajaa.munazzimmeemalef.presentation.calendar

data class HijriDate(
    val year: Int,
    val month: Int,
    val day: Int,
)

internal const val MIN_HIJRI_YEAR = 1300
internal const val MAX_HIJRI_YEAR = 1600

internal expect fun hijriDateForTimestamp(timestamp: Long): HijriDate

internal expect fun timestampForHijriDate(year: Int, month: Int, day: Int): Long?

internal expect fun hijriDaysInMonth(year: Int, month: Int): Int

internal fun formatHijriDate(timestamp: Long): String {
    val date = hijriDateForTimestamp(timestamp)
    return "${date.year.toArabicIndicDigits().padStart(4, '٠')}-${date.month.toArabicIndicDigits().padStart(2, '٠')}-${date.day.toArabicIndicDigits().padStart(2, '٠')} هـ"
}

internal fun parseHijriDate(value: String): Long? {
    val normalized = value.trim()
        .removeSuffix("هـ")
        .trim()
        .map(Char::toWesternDigit)
        .joinToString("")
    val parts = normalized.split('-')
    if (parts.size != 3 || parts[0].length != 4 || parts[1].length != 2 || parts[2].length != 2) return null
    if (parts.any { part -> part.any { !it.isDigit() } }) return null

    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (year !in MIN_HIJRI_YEAR..MAX_HIJRI_YEAR || month !in 1..12) return null

    return timestampForHijriDate(year, month, day)
}

internal fun Int.toArabicIndicDigits(): String = toString().map { digit ->
    if (digit in '0'..'9') '٠' + (digit - '0') else digit
}.joinToString("")

internal fun Char.toWesternDigit(): Char = when (this) {
    in '٠'..'٩' -> '0' + (this - '٠')
    in '۰'..'۹' -> '0' + (this - '۰')
    else -> this
}

internal val HIJRI_MONTH_NAMES = listOf(
    "محرم",
    "صفر",
    "ربيع الأول",
    "ربيع الآخر",
    "جمادى الأولى",
    "جمادى الآخرة",
    "رجب",
    "شعبان",
    "رمضان",
    "شوال",
    "ذو القعدة",
    "ذو الحجة",
)