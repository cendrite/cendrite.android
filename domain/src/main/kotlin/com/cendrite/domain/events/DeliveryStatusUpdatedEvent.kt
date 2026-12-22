package com.cendrite.domain.events

import com.cendrite.domain.enums.DeliveryStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
@SerialName(DeliveryStatusUpdatedEvent.TYPE)
class DeliveryStatusUpdatedEvent(
    override val id: String,
    val senderId: String,
    @Serializable(with = InstantSerializer::class)
    override val occurredOn: Instant,
    val chatId: String,
    val messageIds: List<String>,
    val deliveryStatus: DeliveryStatus,
    val connectionIds: List<String>,
) : DomainEvent() {
    override val type: String
        get() = TYPE

    companion object {
        const val TYPE = "DeliveryStatusUpdatedEvent"
    }
}
