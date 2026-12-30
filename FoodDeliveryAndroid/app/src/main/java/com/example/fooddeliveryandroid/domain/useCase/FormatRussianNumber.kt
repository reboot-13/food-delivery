package com.example.fooddeliveryandroid.domain.useCase

fun russianPhoneDigits(input: String): String {
    val digits = input.filter { it in '0'..'9' }
    val hasPrefix = input.trimStart().startsWith("+7") ||
        (digits.length == 11 && digits.first() in "78")
    return (if (hasPrefix) digits.drop(1) else digits).take(10)
}

fun formatRussianPhoneNumber(input: String): String {
    val digits = russianPhoneDigits(input)

    return buildString {
        append("+7")

        if (digits.isNotEmpty()) {
            append(" (")
            append(digits.take(3))

            if (digits.length >= 3) {
                append(")")
            }
        }

        if (digits.length > 3) {
            append(" ")
            append(digits.substring(3, minOf(digits.length, 6)))
        }

        if (digits.length > 6) {
            append("-")
            append(digits.substring(6, minOf(digits.length, 8)))
        }

        if (digits.length > 8) {
            append("-")
            append(digits.substring(8, minOf(digits.length, 10)))
        }
    }
}
