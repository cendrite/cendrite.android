package com.cendrite.presentation.features.link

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

class LinkScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val codes = mutableListOf<String>()
    private var cancelled = 0

    @Test
    fun anEmptyCodeShowsAnError() {
        show(LinkState())

        compose.onNodeWithText("Continue").performScrollTo().performClick()

        compose.onNodeWithText("Enter the code shown on your other device.").assertExists()
        assertEquals(emptyList<String>(), codes)
    }

    @Test
    fun theCodeIsSentInCapitals() {
        show(LinkState())
        compose.onNodeWithContentDescription("Code").performTextInput("abcde-12345")

        compose.onNodeWithText("Continue").performScrollTo().performClick()

        assertEquals(listOf("ABCDE-12345"), codes)
    }

    @Test
    fun theFingerprintIsShownUntilCancelled() {
        show(LinkState(fingerprint = "482 913"))
        compose.onNodeWithText("482 913").assertExists()

        compose.onNodeWithText("Cancel").performClick()

        assertEquals(1, cancelled)
    }

    private fun show(state: LinkState) = compose.setContent {
        CendriteTheme {
            LinkScreen(state, onSubmit = { codes.add(it) }, onCancel = { cancelled++ }, onRecover = {}, onBack = {})
        }
    }
}
