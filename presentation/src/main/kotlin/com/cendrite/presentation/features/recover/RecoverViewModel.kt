package com.cendrite.presentation.features.recover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cendrite.application.features.authentication.queries.getrecoverywordlist.GetRecoveryWordlistQuery
import com.cendrite.application.features.authentication.queries.getrecoverywordlist.GetRecoveryWordlistQueryHandler
import com.cendrite.domain.common.Result
import com.cendrite.presentation.common.components.onboarding.findInvalidWords
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecoverViewModel @Inject constructor(
    private val getRecoveryWordlist: GetRecoveryWordlistQueryHandler,
) : ViewModel() {
    private val mutableState = MutableStateFlow(RecoverState())
    val state: StateFlow<RecoverState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val result = getRecoveryWordlist.handle(GetRecoveryWordlistQuery())
            if (result is Result.Success) mutableState.update { it.copy(wordlist = result.value) }
        }
    }

    fun setWords(index: Int, input: String) {
        val parts = input.trim().split(WHITESPACE)
        val values = if (parts.size > 1) parts else listOf(input.trim())

        mutableState.update { current ->
            val changed = index until minOf(index + values.size, current.words.size)
            current.copy(
                words = current.words.mapIndexed { i, word -> if (i in changed) values[i - index] else word },
                invalid = current.invalid - changed.toSet(),
                error = null,
            )
        }
    }

    fun recover() {
        mutableState.update { current ->
            val invalid = findInvalidWords(current.words, current.wordlist)
            current.copy(invalid = invalid, error = if (invalid.isEmpty()) null else INVALID_WORDS)
        }
    }

    private companion object {
        val WHITESPACE = Regex("\\s+")
        const val INVALID_WORDS =
            "Some words are missing or not in the word list. Check the highlighted boxes."
    }
}
