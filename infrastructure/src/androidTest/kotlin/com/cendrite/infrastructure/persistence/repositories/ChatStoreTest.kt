package com.cendrite.infrastructure.persistence.repositories

import com.cendrite.domain.aggregates.Chat
import com.cendrite.domain.entities.ChatMember
import com.cendrite.domain.entities.Message
import com.cendrite.domain.entities.MessageMedia
import com.cendrite.domain.enums.ChatPrivileges
import com.cendrite.domain.enums.DeliveryStatus
import com.cendrite.infrastructure.persistence.TestDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class ChatStoreTest {
    @get:Rule
    val testDatabase = TestDatabase()

    private val store by lazy { ChatStore(testDatabase.database) }

    @Test
    fun createStoresTheChatWithItsMembers() = runTest {
        store.create(createChat("chat", groupName = "Group", members = listOf(createMember("member"))))

        val stored = store.getChatWithMembers("chat")

        assertEquals("Group", stored.groupName)
        assertEquals(0L, stored.messageTtl)
        assertFalse(stored.muted)
        assertTrue(stored.listed)
        val member = stored.members.single()
        assertEquals("chat", member.chatId)
        assertEquals(ChatPrivileges.Admin, member.privilege)
        assertEquals("tag-member", member.userTag)
        assertEquals("Name member", member.displayName)
        assertEquals(listOf("device-1", "device-2"), member.connectionIds)
    }

    @Test
    fun memberChangesOnlyAffectThatMember() = runTest {
        store.create(createChat("chat"))
        store.addMembers(listOf(createMember("first"), createMember("second"), createMember("third")))

        store.setMemberPrivilege("first", ChatPrivileges.Owner)
        store.setMemberDevices("first", listOf("device-3"))
        store.removeMembers(listOf("third"))

        val members = store.getChatWithMembers("chat").members
        assertEquals(listOf("first", "second"), members.map { it.id })
        assertEquals(listOf(ChatPrivileges.Owner, ChatPrivileges.Admin), members.map { it.privilege })
        assertEquals(listOf(listOf("device-3"), listOf("device-1", "device-2")), members.map { it.connectionIds })
    }

    @Test
    fun getChatsReturnsListedChatsByLatestMessage() = runTest {
        store.create(createChat("old"))
        store.create(createChat("new"))
        store.create(createChat("empty"))
        store.create(createChat("hidden", listed = false))
        store.storeMessage(createMessage("old-1", "old", 5))
        store.storeMessage(createMessage("new-1", "new", 1))
        store.storeMessage(createMessage("new-2", "new", 10))
        store.storeMessage(createMessage("hidden-1", "hidden", 20))

        val chats = store.getChats(10)

        assertEquals(listOf("new", "old", "empty"), chats.map { it.id })
        assertEquals(listOf("new-2"), chats.first().messages.map { it.id })
        assertEquals(listOf("new"), store.getChats(1).map { it.id })
    }

    @Test
    fun markListedShowsAHiddenChat() = runTest {
        store.create(createChat("chat", listed = false))

        store.markListed("chat")

        assertEquals(listOf("chat"), store.getChats(10).map { it.id })
    }

    @Test
    fun setGroupNameChangesTheName() = runTest {
        store.create(createChat("chat"))

        store.setGroupName("chat", "Renamed")

        assertEquals("Renamed", store.getChat("chat")!!.groupName)
    }

    @Test
    fun getMessagesPagesFromTheNewest() = runTest {
        store.create(createChat("chat"))
        (1L..5L).forEach { store.storeMessage(createMessage("message-$it", "chat", it)) }

        assertEquals(listOf("message-5", "message-4"), store.getMessages("chat", skip = 0, take = 2).map { it.id })
        assertEquals(listOf("message-3", "message-2"), store.getMessages("chat", skip = 2, take = 2).map { it.id })
        assertEquals(listOf("message-1"), store.getMessages("chat", skip = 4, take = 2).map { it.id })
    }

    @Test
    fun storeMessageKeepsEveryField() = runTest {
        store.create(createChat("chat"))
        val message = Message(
            id = "message",
            chatId = "chat",
            senderId = "sender",
            timestamp = Instant.ofEpochMilli(1_766_361_600_123),
            content = "Hello",
            messageMedia = listOf(MessageMedia("media", "image/png", "message")),
            deliveryStatus = DeliveryStatus.Received,
            messageToken = "token",
            senderName = "Kris",
        )

        store.storeMessage(message)
        store.storeMessage(message)

        val stored = store.getMessage("chat", "message")!!
        assertEquals("sender", stored.senderId)
        assertEquals(message.timestamp, stored.timestamp)
        assertEquals("Hello", stored.content)
        assertEquals(DeliveryStatus.Received, stored.deliveryStatus)
        assertEquals("token", stored.messageToken)
        assertEquals("Kris", stored.senderName)
        assertEquals(listOf("media"), stored.messageMedia.map { it.id })
        assertEquals("image/png", stored.messageMedia.single().type)
        assertEquals(listOf("media"), store.getMediaIds("chat"))
        assertNull(store.getMessage("other", "message"))
    }

    @Test
    fun getNextPendingMessageReturnsTheOldest() = runTest {
        store.create(createChat("chat"))
        store.storeMessage(createMessage("sent", "chat", 1, DeliveryStatus.Sent))
        store.storeMessage(createMessage("newer", "chat", 3))
        store.storeMessage(createMessage("older", "chat", 2))

        assertEquals("older", store.getNextPendingMessage()!!.id)

        store.markMessage("older", DeliveryStatus.Sent)
        store.markMessage("newer", DeliveryStatus.Sent)
        assertNull(store.getNextPendingMessage())
    }

    @Test
    fun updateDeliveryStatusOnlyChangesTheGivenMessagesInTheChat() = runTest {
        store.create(createChat("chat"))
        store.create(createChat("other"))
        store.storeMessage(createMessage("first", "chat", 1))
        store.storeMessage(createMessage("second", "chat", 2))
        store.storeMessage(createMessage("elsewhere", "other", 3))

        store.updateDeliveryStatus("chat", listOf("first", "elsewhere"), DeliveryStatus.Read)

        assertEquals(DeliveryStatus.Read, store.getMessage("chat", "first")!!.deliveryStatus)
        assertEquals(DeliveryStatus.Pending, store.getMessage("chat", "second")!!.deliveryStatus)
        assertEquals(DeliveryStatus.Pending, store.getMessage("other", "elsewhere")!!.deliveryStatus)
    }

    @Test
    fun deleteChatRemovesEverythingInIt() = runTest {
        store.create(createChat("chat", members = listOf(createMember("member"))))
        store.storeMessage(createMessage("message", "chat", 1))

        store.deleteChat("chat")

        assertNull(store.getChat("chat"))
        assertFalse(store.hasMessage("message"))
        assertTrue(testDatabase.database.chatMemberQueries.getByChatId("chat").executeAsList().isEmpty())
        assertTrue(testDatabase.database.chatMemberConnectionIdQueries.getByMemberId("member").executeAsList().isEmpty())
    }

    private fun createChat(
        id: String,
        groupName: String? = null,
        members: List<ChatMember> = emptyList(),
        listed: Boolean = true,
    ): Chat = Chat(id, members, emptyList(), groupName, listed = listed)

    private fun createMember(id: String): ChatMember =
        ChatMember(id, "chat", ChatPrivileges.Admin, "tag-$id", "Name $id", listOf("device-1", "device-2"))

    private fun createMessage(
        id: String,
        chatId: String,
        second: Long,
        status: DeliveryStatus = DeliveryStatus.Pending,
    ): Message = Message(id, chatId, "sender", Instant.ofEpochSecond(second), "Hello", emptyList(), status)
}
