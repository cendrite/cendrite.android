package com.cendrite.presentation.common.components.loading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrambleTest {
    @Test
    fun `cipherOf keeps the length`() {
        assertEquals("Loading".length, cipherOf("Loading").length)
    }

    @Test
    fun `scrambleFrame settles from the left`() {
        val frame = scrambleFrame("0123456789", "Setting up", 0.5f)

        assertTrue(frame.startsWith("Setti"))
        assertTrue(frame.endsWith("9"))
        assertEquals(10, frame.length)
    }

    @Test
    fun `scrambleFrame ends on the text`() {
        assertEquals("Loading", scrambleFrame("a longer cipher", "Loading", 1f))
    }
}
