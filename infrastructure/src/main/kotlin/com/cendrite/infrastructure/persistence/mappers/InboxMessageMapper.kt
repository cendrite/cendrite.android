package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.infrastructure.models.InboxMessage
import com.cendrite.infrastructure.persistence.schema.Inbox_message
import java.time.Instant

internal fun Inbox_message.toModel(): InboxMessage =
    InboxMessage(
        messageId = message_id,
        senderId = sender_id,
        content = content,
        receivedAt = Instant.ofEpochMilli(received_at),
        isDecrypted = is_decrypted,
        nextAttemptAt = Instant.ofEpochMilli(next_attempt_at),
        attempts = attempts,
        groupId = group_id,
        sequence = sequence,
    )
