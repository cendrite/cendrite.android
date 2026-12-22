package com.cendrite.domain.entities

import com.cendrite.domain.enums.DeliveryStatus
import java.time.Instant

class Message(
    val id: String,
    val chatId: String,
    val senderId: String,
    val timestamp: Instant,
    val content: String,
    val messageMedia: List<MessageMedia>,
    val deliveryStatus: DeliveryStatus,
    val messageToken: String? = null,
    val senderName: String? = null,
)
