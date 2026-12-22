package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.domain.events.DomainEvent
import com.cendrite.infrastructure.persistence.schema.Outbox_event
import kotlinx.serialization.json.Json

internal fun DomainEvent.toContent(): String = Json.encodeToString(DomainEvent.serializer(), this)

internal fun Outbox_event.toDomain(): DomainEvent = Json.decodeFromString(DomainEvent.serializer(), content)
