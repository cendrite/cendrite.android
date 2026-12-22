package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.domain.entities.MessageMedia
import com.cendrite.domain.enums.DeliveryStatus
import com.cendrite.infrastructure.persistence.schema.Message
import com.cendrite.infrastructure.persistence.schema.Message_media
import java.time.Instant
import com.cendrite.domain.entities.Message as DomainMessage

internal fun Message.toDomain(media: List<Message_media>): DomainMessage =
    DomainMessage(
        id = id,
        chatId = chat_id,
        senderId = sender_id,
        timestamp = Instant.ofEpochMilli(timestamp),
        content = content,
        messageMedia = media.map { it.toDomain() },
        deliveryStatus = DeliveryStatus.fromValue(delivery_status.toInt()),
        messageToken = message_token,
        senderName = sender_name,
    )

private fun Message_media.toDomain(): MessageMedia = MessageMedia(id, type, message_id)
