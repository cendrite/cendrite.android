package com.cendrite.presentation.common.components.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class OnboardingValidationTest {
    private val wordlist = listOf("abandon", "ability", "able", "about", "above", "absent", "zoo")

    @Test
    fun `validateUsername checks the trimmed length`() {
        assertNotNull(validateUsername(" al "))
        assertNull(validateUsername("ali"))
        assertNull(validateUsername(" " + "a".repeat(20) + " "))
        assertNotNull(validateUsername("a".repeat(21)))
    }

    @Test
    fun `findInvalidWords returns the positions of unknown words`() {
        assertEquals(setOf(1, 3), findInvalidWords(listOf("About ", "", "zoo", "cendrite"), wordlist))
    }

    @Test
    fun `suggestWords returns the first five matches`() {
        assertEquals(listOf("abandon", "ability", "able", "about", "above"), suggestWords("AB", wordlist))
        assertEquals(emptyList<String>(), suggestWords(" ", wordlist))
    }

    @Test
    fun `suggestWords is empty once the word is complete`() {
        assertEquals(listOf("zoo"), suggestWords("zo", wordlist))
        assertEquals(emptyList<String>(), suggestWords("zoo", wordlist))
    }
}
