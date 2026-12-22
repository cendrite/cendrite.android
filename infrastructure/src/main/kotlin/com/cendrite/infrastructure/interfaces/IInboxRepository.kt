package com.cendrite.infrastructure.interfaces

import com.cendrite.infrastructure.models.InboxMessage
import java.time.Instant

internal interface IInboxRepository {
    suspend fun saveMessage(message: InboxMessage)

    suspend fun getMessage(now: Instant): InboxMessage?

    suspend fun saveDecryptedContent(sequence: Long, content: String)

    suspend fun scheduleRetry(sequence: Long, nextAttemptAt: Instant, groupId: String?)

    suspend fun makeMessagesReady(groupId: String, now: Instant)

    suspend fun deleteMessage(sequence: Long)

    suspend fun deleteAll()
}
