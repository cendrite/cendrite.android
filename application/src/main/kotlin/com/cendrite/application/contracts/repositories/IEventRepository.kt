package com.cendrite.application.contracts.repositories

import com.cendrite.domain.events.DomainEvent

interface IEventRepository {
    suspend fun appendEvent(event: DomainEvent)

    suspend fun getEventById(id: String): DomainEvent?
}
