package com.example.nexcashapplication.core.extension

fun String.toShortLabel(maxLength: Int = 3): String {
    val words = trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> ""
        words.size == 1 -> words[0].take(maxLength).uppercase()
        else -> words.take(maxLength).map { it.first() }.joinToString("").uppercase()
    }
}