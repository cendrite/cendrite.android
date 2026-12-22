package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.infrastructure.interfaces.IInboxRepository
import com.cendrite.infrastructure.models.InboxMessage
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

internal class InboxRepository @Inject constructor(
    private val database: CendriteDatabase,
) : IInboxRepository {
    override suspend fun saveMessage(message: InboxMessage) {
        withContext(Dispatchers.IO) {
            database.inboxMessageQueries.insert(
                message_id = message.messageId,
                sender_id = message.senderId,
                content = message.content,
                is_decrypted = message.isDecrypted,
                received_at = message.receivedAt.toEpochMilli(),
                next_attempt_at = message.nextAttemptAt.toEpochMilli(),
                attempts = message.attempts,
                group_id = message.groupId,
            )
        }
    }

    override suspend fun getMessage(now: Instant): InboxMessage? = withContext(Dispatchers.IO) {
        database.inboxMessageQueries.getNext(now.toEpochMilli()).executeAsOneOrNull()?.toModel()
    }

    override suspend fun saveDecryptedContent(sequence: Long, content: String) {
        withContext(Dispatchers.IO) { database.inboxMessageQueries.saveDecryptedContent(content, sequence) }
    }

    override suspend fun scheduleRetry(sequence: Long, nextAttemptAt: Instant, groupId: String?) {
        withContext(Dispatchers.IO) {
            database.inboxMessageQueries.scheduleRetry(nextAttemptAt.toEpochMilli(), groupId, sequence)
        }
    }

    override suspend fun makeMessagesReady(groupId: String, now: Instant) {
        withContext(Dispatchers.IO) {
            database.inboxMessageQueries.makeReady(now = now.toEpochMilli(), groupId = groupId)
        }
    }

    override suspend fun deleteMessage(sequence: Long) {
        withContext(Dispatchers.IO) { database.inboxMessageQueries.delete(sequence) }
    }

    override suspend fun deleteAll() {
        withContext(Dispatchers.IO) { database.inboxMessageQueries.deleteAll() }
    }
}
