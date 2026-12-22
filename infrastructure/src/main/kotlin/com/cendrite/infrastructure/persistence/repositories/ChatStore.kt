package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.application.contracts.repositories.IChatStore
import com.cendrite.domain.aggregates.Chat
import com.cendrite.domain.entities.ChatMember
import com.cendrite.domain.entities.Message
import com.cendrite.domain.enums.ChatPrivileges
import com.cendrite.domain.enums.DeliveryStatus
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.mappers.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.cendrite.infrastructure.persistence.schema.Message as MessageRow

internal class ChatStore @Inject constructor(
    private val database: CendriteDatabase,
) : IChatStore {
    override suspend fun create(chat: Chat) = inTransaction {
        database.chatQueries.save(chat.id, chat.groupName, chat.messageTtl, chat.muted, chat.muteTimer, chat.listed)
        chat.members.forEach(::saveMember)
        chat.messages.forEach(::saveMessage)
    }

    override suspend fun addMembers(members: List<ChatMember>) = inTransaction {
        members.forEach(::saveMember)
    }

    override suspend fun removeMembers(memberIds: List<String>) = inTransaction {
        memberIds.chunked(MAX_IDS).forEach { database.chatMemberQueries.delete(it) }
    }

    override suspend fun getMediaIds(chatId: String): List<String> = inTransaction {
        database.messageMediaQueries.getIdsByChatId(chatId).executeAsList()
    }

    override suspend fun setGroupName(chatId: String, name: String?) = inTransaction {
        database.chatQueries.setGroupName(name, chatId)
        Unit
    }

    override suspend fun setMemberPrivilege(memberId: String, privilege: ChatPrivileges) = inTransaction {
        database.chatMemberQueries.setPrivilege(privilege.value.toLong(), memberId)
        Unit
    }

    override suspend fun setMemberDevices(memberId: String, connectionIds: List<String>) = inTransaction {
        saveMemberDevices(memberId, connectionIds)
    }

    override suspend fun markListed(chatId: String) = inTransaction {
        database.chatQueries.markListed(chatId)
        Unit
    }

    override suspend fun storeMessage(message: Message) = inTransaction {
        saveMessage(message)
    }

    override suspend fun getChat(chatId: String): Chat? = inTransaction {
        database.chatQueries.get(chatId).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun getChatWithMembers(chatId: String): Chat = inTransaction {
        val chat = database.chatQueries.get(chatId).executeAsOneOrNull() ?: error("Chat with ID $chatId not found")
        chat.toDomain(members = readMembers(chatId))
    }

    override suspend fun getChats(limit: Int): List<Chat> = inTransaction {
        database.chatQueries.getListed(limit.toLong()).executeAsList().map { chat ->
            chat.toDomain(
                members = readMembers(chat.id),
                messages = readMessages(chat.id, skip = 0, take = 1),
            )
        }
    }

    override suspend fun hasMessage(messageId: String): Boolean = inTransaction {
        database.messageQueries.exists(messageId).executeAsOne()
    }

    override suspend fun getMessage(chatId: String, messageId: String): Message? = inTransaction {
        database.messageQueries.get(chatId, messageId).executeAsOneOrNull()?.let(::readMessage)
    }

    override suspend fun getMessages(chatId: String, skip: Int, take: Int): List<Message> = inTransaction {
        readMessages(chatId, skip, take)
    }

    override suspend fun getNextPendingMessage(): Message? = inTransaction {
        database.messageQueries.getOldestWithStatus(DeliveryStatus.Pending.value.toLong())
            .executeAsOneOrNull()
            ?.let(::readMessage)
    }

    override suspend fun markMessage(messageId: String, status: DeliveryStatus) = inTransaction {
        database.messageQueries.setDeliveryStatus(status.value.toLong(), messageId)
        Unit
    }

    override suspend fun updateDeliveryStatus(
        chatId: String,
        messageIds: List<String>,
        status: DeliveryStatus,
    ) = inTransaction {
        messageIds.chunked(MAX_IDS).forEach {
            database.messageQueries.setDeliveryStatusInChat(status.value.toLong(), chatId, it)
        }
    }

    override suspend fun deleteChat(chatId: String) = inTransaction {
        database.chatQueries.delete(chatId)
        Unit
    }

    override suspend fun clear() = inTransaction {
        database.chatQueries.deleteAll()
        Unit
    }

    private suspend fun <T> inTransaction(block: () -> T): T = withContext(Dispatchers.IO) {
        database.transactionWithResult { block() }
    }

    private fun saveMember(member: ChatMember) {
        database.chatMemberQueries.save(
            id = member.id,
            chat_id = member.chatId,
            privilege = member.privilege.value.toLong(),
            user_tag = member.userTag,
            display_name = member.displayName,
            avatar_key = member.avatarKey,
        )
        saveMemberDevices(member.id, member.connectionIds)
    }

    private fun saveMemberDevices(memberId: String, connectionIds: List<String>) {
        database.chatMemberConnectionIdQueries.deleteByMemberId(memberId)
        connectionIds.forEach { database.chatMemberConnectionIdQueries.insert(memberId, it) }
    }

    private fun saveMessage(message: Message) {
        database.messageQueries.save(
            id = message.id,
            chat_id = message.chatId,
            message_token = message.messageToken,
            sender_id = message.senderId,
            sender_name = message.senderName,
            content = message.content,
            delivery_status = message.deliveryStatus.value.toLong(),
            timestamp = message.timestamp.toEpochMilli(),
        )
        database.messageMediaQueries.deleteByMessageId(message.id)
        message.messageMedia.forEach { database.messageMediaQueries.insert(it.id, it.messageId, it.type) }
    }

    private fun readMembers(chatId: String): List<ChatMember> =
        database.chatMemberQueries.getByChatId(chatId).executeAsList().map { member ->
            member.toDomain(database.chatMemberConnectionIdQueries.getByMemberId(member.id).executeAsList())
        }

    private fun readMessages(chatId: String, skip: Int, take: Int): List<Message> =
        database.messageQueries.getPage(chatId = chatId, take = take.toLong(), skip = skip.toLong())
            .executeAsList()
            .map(::readMessage)

    private fun readMessage(message: MessageRow): Message =
        message.toDomain(database.messageMediaQueries.getByMessageId(message.id).executeAsList())

    private companion object {
        const val MAX_IDS = 500
    }
}
