package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.aggregates.User
import com.cendrite.infrastructure.persistence.TestDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class UserRepositoryTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val repository by lazy { UserRepository(testDatabase.database) }

    @Test
    fun createStoresTheUserWithItsConnections() = runTest {
        repository.create(createUser())

        val stored = repository.get()

        assertEquals("user", stored.id)
        assertEquals("kris", stored.username)
        assertEquals("123456789012", stored.userTag)
        assertEquals("avatar", stored.avatarKey)
        assertNull(stored.displayName)
        assertEquals(listOf("first", "second"), stored.connectionIds.map { it.connectionId })
    }

    @Test
    fun updateReplacesValuesAndConnections() = runTest {
        repository.create(createUser())
        val user = repository.get()
        user.removeAvatar()
        user.changeDisplayName("Kris")
        user.removeConnectionId("first")
        user.addConnectionId("third")

        repository.update(user)

        val stored = repository.get()
        assertNull(stored.avatarKey)
        assertEquals("Kris", stored.displayName)
        assertEquals(listOf("second", "third"), stored.connectionIds.map { it.connectionId })
    }

    @Test
    fun deleteRemovesTheUserAndItsConnections() = runTest {
        repository.create(createUser())

        repository.delete()

        assertTrue(runCatching { repository.get() }.isFailure)
        assertTrue(testDatabase.database.userConnectionIdQueries.getByUserId("user").executeAsList().isEmpty())
    }

    private fun createUser(): User =
        User("user", "kris", "123456789012", "avatar", null).apply {
            addConnectionId("first")
            addConnectionId("second")
        }
}
