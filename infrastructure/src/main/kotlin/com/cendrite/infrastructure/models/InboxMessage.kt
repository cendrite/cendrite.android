package com.cendrite.infrastructure.models

import java.time.Instant

internal class InboxMessage(
    val messageId: String,
    val senderId: String,
    val content: String,
    val receivedAt: Instant,
    val isDecrypted: Boolean = false,
    val nextAttemptAt: Instant = receivedAt,
    val attempts: Long = 0,
    val groupId: String? = null,
    val sequence: Long = 0,
)
