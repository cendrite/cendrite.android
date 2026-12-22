package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.enums.DeliveryStatus
import com.cendrite.domain.events.DeliveryStatusUpdatedEvent
import com.cendrite.domain.events.MessageSentEvent
import com.cendrite.infrastructure.persistence.TestDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class EventRepositoryTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val repository by lazy { EventRepository(testDatabase.database) }

    @Test
    fun restoresAMessageSentEvent() = runTest {
        repository.appendEvent(createMessageSentEvent("event", "chat", 1))

        val stored = repository.getEventById("event") as MessageSentEvent

        assertEquals("chat", stored.chatId)
        assertEquals("message-event", stored.messageId)
        assertEquals(listOf("device"), stored.connectionIds)
        assertEquals(listOf("tag"), stored.participants)
        assertEquals(Instant.ofEpochSecond(1), stored.occurredOn)
    }

    @Test
    fun restoresADeliveryStatusUpdatedEvent() = runTest {
        repository.appendEvent(createDeliveryEvent("event", "chat"))

        val stored = repository.getEventById("event") as DeliveryStatusUpdatedEvent

        assertEquals("sender", stored.senderId)
        assertEquals("chat", stored.chatId)
        assertEquals(listOf("first", "second"), stored.messageIds)
        assertEquals(DeliveryStatus.Read, stored.deliveryStatus)
        assertEquals(listOf("device"), stored.connectionIds)
    }

    @Test
    fun getEventsReturnsUnprocessedEventsOfTheTypeInOrder() = runTest {
        repository.appendEvent(createMessageSentEvent("third", "chat", 3))
        repository.appendEvent(createMessageSentEvent("first", "chat", 1))
        repository.appendEvent(createMessageSentEvent("second", "chat", 2))
        repository.appendEvent(createDeliveryEvent("delivery", "chat"))
        repository.markAsFailed("first", "failed")

        assertEquals(listOf("second", "third"), repository.getEvents(MessageSentEvent.TYPE, 10).map { it.id })
        assertEquals(listOf("second"), repository.getEvents(MessageSentEvent.TYPE, 1).map { it.id })
        assertEquals("delivery", repository.getEvent(DeliveryStatusUpdatedEvent.TYPE)!!.id)
        assertNotNull(repository.getEventById("first"))
    }

    @Test
    fun appendEventAgainMakesAFailedEventPending() = runTest {
        repository.appendEvent(createMessageSentEvent("event", "chat", 1))
        repository.markAsFailed("event", "failed")

        repository.appendEvent(createMessageSentEvent("event", "chat", 2))

        assertEquals("event", repository.getEvent(MessageSentEvent.TYPE)!!.id)
    }

    @Test
    fun deleteForGroupOnlyDeletesMessagesInTheGroup() = runTest {
        repository.appendEvent(createMessageSentEvent("inside", "group", 1))
        repository.appendEvent(createMessageSentEvent("outside", "chat", 2))

        repository.deleteForGroup("group")

        assertNull(repository.getEventById("inside"))
        assertNotNull(repository.getEventById("outside"))
    }

    @Test
    fun deleteEventRemovesTheEvent() = runTest {
        repository.appendEvent(createMessageSentEvent("event", "chat", 1))

        repository.deleteEvent("event")

        assertNull(repository.getEventById("event"))
    }

    private fun createMessageSentEvent(id: String, chatId: String, second: Long): MessageSentEvent =
        MessageSentEvent(id, chatId, "message-$id", listOf("device"), listOf("tag"), Instant.ofEpochSecond(second))

    private fun createDeliveryEvent(id: String, chatId: String): DeliveryStatusUpdatedEvent =
        DeliveryStatusUpdatedEvent(
            id = id,
            senderId = "sender",
            occurredOn = Instant.ofEpochSecond(1),
            chatId = chatId,
            messageIds = listOf("first", "second"),
            deliveryStatus = DeliveryStatus.Read,
            connectionIds = listOf("device"),
        )
}
