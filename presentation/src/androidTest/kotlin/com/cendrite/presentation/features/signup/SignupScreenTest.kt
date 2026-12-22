package com.cendrite.presentation.features.signup

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.cendrite.presentation.common.theme.CendriteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SignupScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val usernames = mutableListOf<String>()
    private val answers = mutableListOf<List<String>>()
    private var phraseSaved = 0

    @Test
    fun aShortUsernameShowsAnError() {
        show(SignupState())
        compose.onNodeWithContentDescription("Username").performTextInput("al")

        compose.onNodeWithText("Continue").performScrollTo().performClick()

        compose.onNodeWithText("Use at least 3 characters.").assertExists()
        assertEquals(emptyList<String>(), usernames)
    }

    @Test
    fun aValidUsernameContinues() {
        show(SignupState())
        compose.onNodeWithContentDescription("Username").performTextInput(" alice ")

        compose.onNodeWithText("Continue").performScrollTo().performClick()

        assertEquals(listOf("alice"), usernames)
    }

    @Test
    fun thePhraseMustBeWrittenDownFirst() {
        show(SignupState(SignupStep.Phrase, words = List(11) { "abandon" } + "about"))
        compose.onNodeWithText("about").assertIsDisplayed()
        compose.onNodeWithText("Continue").assertIsNotEnabled()

        compose.onNodeWithText("I've written down all 12 words").performScrollTo().performClick()
        compose.onNodeWithText("Continue").performScrollTo().assertIsEnabled().performClick()

        assertEquals(1, phraseSaved)
    }

    @Test
    fun everyWordMustBeConfirmed() {
        show(SignupState(SignupStep.Confirm, confirmIndices = listOf(1, 6, 10)))
        compose.onNodeWithContentDescription("Word 2").performTextInput("Abandon")
        compose.onNodeWithContentDescription("Word 7").performTextInput("ability ")
        compose.onNodeWithText("Create account").assertIsNotEnabled()

        compose.onNodeWithContentDescription("Word 11").performTextInput("about")
        compose.onNodeWithText("Create account").performScrollTo().performClick()

        assertEquals(listOf(listOf("abandon", "ability", "about")), answers)
    }

    private fun show(state: SignupState) = compose.setContent {
        CendriteTheme {
            SignupScreen(
                state = state,
                onChooseUsername = { usernames.add(it) },
                onPhraseSaved = { phraseSaved++ },
                onConfirm = { answers.add(it) },
                onStepBack = {},
                onLink = {},
                onRecover = {},
            )
        }
    }
}
