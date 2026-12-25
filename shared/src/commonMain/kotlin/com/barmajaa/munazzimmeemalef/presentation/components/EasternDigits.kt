package com.barmajaa.munazzimmeemalef.presentation.components

internal fun Char.toEasternDigit(): Char = when (this) {
    in '0'..'9' -> '٠' + (this - '0')
    in '۰'..'۹' -> '٠' + (this - '۰')
    else -> this
}

internal fun String.toEasternDigits(): String =
    map(Char::toEasternDigit).joinToString("")

internal fun Int.toEasternDigits(): String = toString().toEasternDigits()

internal fun Long.toEasternDigits(): String = toString().toEasternDigits()

internal fun String.toWesternDigits(): String = map { character ->
    when (character) {
        in '٠'..'٩' -> '0' + (character - '٠')
        in '۰'..'۹' -> '0' + (character - '۰')
        else -> character
    }
}.joinToString("")

internal fun Int.toWesternDigits(): String = toString()

internal fun Long.toWesternDigits(): String = toString()
