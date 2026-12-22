package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.infrastructure.models.InboxMessage
import com.cendrite.infrastructure.persistence.TestDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class InboxRepositoryTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val repository by lazy { InboxRepository(testDatabase.database) }
    private val now = Instant.ofEpochSecond(100)

    @Test
    fun returnsMessagesInTheOrderTheyArrived() = runTest {
        repository.saveMessage(createMessage("first"))
        repository.saveMessage(createMessage("second"))

        val first = repository.getMessage(now)!!
        assertEquals("first", first.messageId)
        assertEquals("sender", first.senderId)
        assertEquals("encrypted", first.content)
        assertEquals(now, first.receivedAt)
        assertFalse(first.isDecrypted)

        repository.deleteMessage(first.sequence)
        assertEquals("second", repository.getMessage(now)!!.messageId)
    }

    @Test
    fun savingTheSameMessageTwiceKeepsTheFirst() = runTest {
        repository.saveMessage(createMessage("message"))
        val sequence = repository.getMessage(now)!!.sequence
        repository.saveDecryptedContent(sequence, "decrypted")

        repository.saveMessage(createMessage("message"))

        val stored = repository.getMessage(now)!!
        assertEquals("decrypted", stored.content)
        assertTrue(stored.isDecrypted)
        repository.deleteMessage(sequence)
        assertNull(repository.getMessage(now))
    }

    @Test
    fun scheduleRetryHidesTheMessageUntilThen() = runTest {
        repository.saveMessage(createMessage("message"))
        val sequence = repository.getMessage(now)!!.sequence

        repository.scheduleRetry(sequence, now.plusSeconds(10), "group")

        assertNull(repository.getMessage(now.plusSeconds(9)))
        val stored = repository.getMessage(now.plusSeconds(10))!!
        assertEquals(1L, stored.attempts)
        assertEquals("group", stored.groupId)
    }

    @Test
    fun makeMessagesReadyOnlyAffectsTheGroup() = runTest {
        repository.saveMessage(createMessage("inside"))
        val inside = repository.getMessage(now)!!.sequence
        repository.scheduleRetry(inside, now.plusSeconds(10), "group")
        repository.saveMessage(createMessage("outside"))
        val outside = repository.getMessage(now)!!.sequence
        repository.scheduleRetry(outside, now.plusSeconds(10), "other")

        repository.makeMessagesReady("group", now)

        assertEquals("inside", repository.getMessage(now)!!.messageId)
        repository.deleteMessage(inside)
        assertNull(repository.getMessage(now))
    }

    private fun createMessage(id: String): InboxMessage = InboxMessage(id, "sender", "encrypted", now)
}
