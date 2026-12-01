package com.example.fooddeliveryandroid.domain.useCase

fun formatRussianPhoneNumber(input: String): String {
    var digits = input.filter { it.isDigit() }

    when {
        input.trimStart().startsWith("+7") -> {
            digits = digits.drop(1)
        }

        digits.length == 11 && (digits.startsWith("7") || digits.startsWith("8")) -> {
            digits = digits.drop(1)
        }
    }

    digits = digits.take(10)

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