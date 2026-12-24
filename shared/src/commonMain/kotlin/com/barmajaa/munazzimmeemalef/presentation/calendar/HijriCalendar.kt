package com.barmajaa.munazzimmeemalef.presentation.calendar

data class HijriDate(
    val year: Int,
    val month: Int,
    val day: Int,
)

internal const val MIN_HIJRI_YEAR = 1389
internal const val MIN_HIJRI_MONTH = 10
internal const val MAX_HIJRI_YEAR = 1600

internal expect fun hijriDateForTimestamp(timestamp: Long): HijriDate

internal expect fun timestampForHijriDate(year: Int, month: Int, day: Int): Long?

internal expect fun hijriDaysInMonth(year: Int, month: Int): Int

internal const val MILLIS_PER_DAY = 86_400_000L

internal fun hijriMonthDaySlots(year: Int, month: Int): List<Int?> {
    val daysInMonth = hijriDaysInMonth(year, month)
    val firstDayMillis = timestampForHijriDate(year, month, 1) ?: return emptyList()
    val firstDayOffset = (((firstDayMillis / MILLIS_PER_DAY + 4) % 7 + 7) % 7).toInt()
    return List(42) { index ->
        (index - firstDayOffset + 1).takeIf { it in 1..daysInMonth }
    }
}

internal fun startOfHijriDay(timestamp: Long): Long = timestamp / MILLIS_PER_DAY * MILLIS_PER_DAY

private const val LTR_ISOLATE_START = '\u2066'
private const val DIRECTIONAL_ISOLATE_END = '\u2069'

internal fun hijriDateDisplayParts(timestamp: Long): List<String> {
    val date = hijriDateForTimestamp(timestamp)
    return listOf(
        date.day.toArabicIndicDigits().padStart(2, '٠'),
        date.month.toArabicIndicDigits().padStart(2, '٠'),
        date.year.toArabicIndicDigits().padStart(4, '٠'),
    )
}

internal fun formatHijriDate(timestamp: Long): String {
    return "$LTR_ISOLATE_START${hijriDateDisplayParts(timestamp).joinToString("-")} هـ$DIRECTIONAL_ISOLATE_END"
}

internal fun parseHijriDate(value: String): Long? {
    val normalized = value.trim()
        .filterNot { it == LTR_ISOLATE_START || it == DIRECTIONAL_ISOLATE_END }
        .removeSuffix("هـ")
        .trim()
        .map(Char::toWesternDigit)
        .joinToString("")
    val parts = normalized.split('-')
    val (yearText, monthText, dayText) = when {
        parts.size == 3 && parts[0].length == 4 && parts[1].length == 2 && parts[2].length == 2 -> {
            Triple(parts[0], parts[1], parts[2])
        }

        parts.size == 3 && parts[0].length == 2 && parts[1].length == 2 && parts[2].length == 4 -> {
            Triple(parts[2], parts[1], parts[0])
        }

        else -> return null
    }
    if (parts.any { part -> part.any { !it.isDigit() } }) return null

    val year = yearText.toIntOrNull() ?: return null
    val month = monthText.toIntOrNull() ?: return null
    val day = dayText.toIntOrNull() ?: return null
    if (year !in MIN_HIJRI_YEAR..MAX_HIJRI_YEAR || month !in 1..12) return null

    return timestampForHijriDate(year, month, day)?.takeIf { it >= 0L }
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