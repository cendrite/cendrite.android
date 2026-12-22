package com.cendrite.application.contracts.repositories

import com.cendrite.domain.aggregates.Chat
import com.cendrite.domain.entities.ChatMember
import com.cendrite.domain.entities.Message
import com.cendrite.domain.enums.ChatPrivileges
import com.cendrite.domain.enums.DeliveryStatus

interface IChatStore {
    suspend fun create(chat: Chat)

    suspend fun addMembers(members: List<ChatMember>)

    suspend fun removeMembers(memberIds: List<String>)

    suspend fun getMediaIds(chatId: String): List<String>

    suspend fun setGroupName(chatId: String, name: String?)

    suspend fun setMemberPrivilege(memberId: String, privilege: ChatPrivileges)

    suspend fun setMemberDevices(memberId: String, connectionIds: List<String>)

    suspend fun markListed(chatId: String)

    suspend fun storeMessage(message: Message)

    suspend fun getChat(chatId: String): Chat?

    suspend fun getChatWithMembers(chatId: String): Chat

    suspend fun getChats(limit: Int): List<Chat>

    suspend fun hasMessage(messageId: String): Boolean

    suspend fun getMessage(chatId: String, messageId: String): Message?

    suspend fun getMessages(chatId: String, skip: Int, take: Int): List<Message>

    suspend fun getNextPendingMessage(): Message?

    suspend fun markMessage(messageId: String, status: DeliveryStatus)

    suspend fun updateDeliveryStatus(chatId: String, messageIds: List<String>, status: DeliveryStatus)

    suspend fun deleteChat(chatId: String)

    suspend fun clear()
}
