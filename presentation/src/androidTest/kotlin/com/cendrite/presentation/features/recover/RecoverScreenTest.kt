package com.cendrite.presentation.features.recover

import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.cendrite.presentation.common.theme.CendriteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecoverScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val changes = mutableListOf<Pair<Int, String>>()
    private val wordlist = listOf("abandon", "ability", "about")

    @Test
    fun typingReportsTheBoxAndText() {
        show(RecoverState(wordlist = wordlist))

        compose.onNodeWithContentDescription("Word 3").performTextInput("ab")

        assertEquals(listOf(2 to "ab"), changes)
    }

    @Test
    fun pickingASuggestionFillsTheBoxAndMovesOn() {
        show(RecoverState(words = listOf("abi") + List(11) { "" }, wordlist = wordlist))
        compose.onNodeWithContentDescription("Word 1").performClick()

        compose.onNodeWithText("ability").performClick()

        assertEquals(listOf(0 to "ability"), changes)
        compose.onNodeWithContentDescription("Word 2").assertIsFocused()
    }

    private fun show(state: RecoverState) = compose.setContent {
        CendriteTheme {
            RecoverScreen(
                state = state,
                onWordsChange = { index, value -> changes.add(index to value) },
                onRecover = {},
                onLink = {},
                onBack = {},
            )
        }
    }
}
