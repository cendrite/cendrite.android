package com.cendrite.presentation.common.components.onboarding

internal const val USERNAME_MIN = 3
internal const val USERNAME_MAX = 20
private const val MAX_SUGGESTIONS = 5

internal fun validateUsername(username: String): String? {
    val length = username.trim().length

    return when {
        length < USERNAME_MIN -> "Use at least $USERNAME_MIN characters."
        length > USERNAME_MAX -> "Use at most $USERNAME_MAX characters."
        else -> null
    }
}

internal fun findInvalidWords(words: List<String>, wordlist: List<String>): Set<Int> {
    val known = wordlist.toSet()

    return words.indices.filterNot { words[it].trim().lowercase() in known }.toSet()
}

internal fun suggestWords(input: String, wordlist: List<String>): List<String> {
    val prefix = input.trim().lowercase()
    if (prefix.isEmpty()) return emptyList()

    val matches = wordlist.asSequence().filter { it.startsWith(prefix) }.take(MAX_SUGGESTIONS).toList()
    return if (matches == listOf(prefix)) emptyList() else matches
}
