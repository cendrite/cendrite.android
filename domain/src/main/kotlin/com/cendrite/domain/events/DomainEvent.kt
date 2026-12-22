package com.cendrite.domain.events

import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
sealed class DomainEvent {
    abstract val id: String
    abstract val occurredOn: Instant
    abstract val type: String
}
