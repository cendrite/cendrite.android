package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.events.DomainEvent
import com.cendrite.domain.events.MessageSentEvent
import com.cendrite.infrastructure.interfaces.IOutboxRepository
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toContent
import com.cendrite.infrastructure.persistence.mappers.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

internal class EventRepository @Inject constructor(
    private val database: CendriteDatabase,
) : IOutboxRepository {
    override suspend fun appendEvent(event: DomainEvent) {
        withContext(Dispatchers.IO) {
            database.outboxEventQueries.save(event.id, event.type, event.toContent(), event.occurredOn.toEpochMilli())
        }
    }

    override suspend fun getEventById(id: String): DomainEvent? = withContext(Dispatchers.IO) {
        database.outboxEventQueries.getById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun getEvents(type: String, count: Int): List<DomainEvent> = withContext(Dispatchers.IO) {
        database.outboxEventQueries.getUnprocessed(type, count.toLong()).executeAsList().map { it.toDomain() }
    }

    override suspend fun getEvent(type: String): DomainEvent? = getEvents(type, 1).firstOrNull()

    override suspend fun markAsFailed(id: String, error: String) {
        withContext(Dispatchers.IO) {
            database.outboxEventQueries.markAsFailed(error, Instant.now().toEpochMilli(), id)
        }
    }

    override suspend fun deleteEvent(id: String) {
        withContext(Dispatchers.IO) { database.outboxEventQueries.delete(id) }
    }

    override suspend fun deleteForGroup(groupId: String) = withContext(Dispatchers.IO) {
        database.transaction {
            database.outboxEventQueries.getAll().executeAsList()
                .map { it.toDomain() }
                .filter { it is MessageSentEvent && it.chatId == groupId }
                .forEach { database.outboxEventQueries.delete(it.id) }
        }
    }

    override suspend fun deleteAll() {
        withContext(Dispatchers.IO) { database.outboxEventQueries.deleteAll() }
    }
}
