package com.cendrite.domain.common

import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorTest {
    @Test
    fun `notFound names the missing type and id`() {
        val error = Error.notFound<String>("42")

        assertEquals(ErrorType.NotFound, error.type)
        assertEquals("Could not find String with ID 42.", error.description)
    }
}
