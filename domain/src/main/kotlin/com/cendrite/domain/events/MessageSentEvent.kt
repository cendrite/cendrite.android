package com.cendrite.domain.events

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
@SerialName(MessageSentEvent.TYPE)
class MessageSentEvent(
    override val id: String,
    val chatId: String,
    val messageId: String,
    val connectionIds: List<String>,
    val participants: List<String>,
    @Serializable(with = InstantSerializer::class)
    override val occurredOn: Instant,
) : DomainEvent() {
    override val type: String
        get() = TYPE

    companion object {
        const val TYPE = "MessageSentEvent"
    }
}
