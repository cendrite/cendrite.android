package com.cendrite.presentation.features.recover

data class RecoverState(
    val words: List<String> = List(WORD_COUNT) { "" },
    val wordlist: List<String> = emptyList(),
    val invalid: Set<Int> = emptySet(),
    val error: String? = null,
    val working: Boolean = false,
) {
    companion object {
        const val WORD_COUNT = 12
    }
}
