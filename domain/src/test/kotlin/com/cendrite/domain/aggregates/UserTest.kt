package com.cendrite.domain.aggregates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserTest {
    private val user = User("user", "kris", "123456789012", null, null)

    @Test
    fun `addConnectionId keeps each connection once`() {
        user.addConnectionId("first")
        user.addConnectionId("second")
        user.addConnectionId("first")

        assertEquals(listOf("first", "second"), user.connectionIds.map { it.connectionId })
        assertEquals(listOf("user", "user"), user.connectionIds.map { it.userId })
    }

    @Test
    fun `removeConnectionId removes only that connection`() {
        user.addConnectionId("first")
        user.addConnectionId("second")

        user.removeConnectionId("first")

        assertEquals(listOf("second"), user.connectionIds.map { it.connectionId })
    }

    @Test
    fun `removeAvatar clears the avatar`() {
        user.setAvatar("avatar")
        assertEquals("avatar", user.avatarKey)

        user.removeAvatar()

        assertNull(user.avatarKey)
    }

    @Test
    fun `changeDisplayName replaces the display name`() {
        user.changeDisplayName("Kris")

        assertEquals("Kris", user.displayName)
    }
}
