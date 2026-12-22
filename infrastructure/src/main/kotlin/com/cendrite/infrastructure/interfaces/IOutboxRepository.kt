package com.cendrite.infrastructure.interfaces

import com.cendrite.application.contracts.repositories.IEventRepository
import com.cendrite.domain.events.DomainEvent

internal interface IOutboxRepository : IEventRepository {
    suspend fun getEvents(type: String, count: Int): List<DomainEvent>

    suspend fun getEvent(type: String): DomainEvent?

    suspend fun markAsFailed(id: String, error: String)

    suspend fun deleteEvent(id: String)

    suspend fun deleteForGroup(groupId: String)

    suspend fun deleteAll()
}
