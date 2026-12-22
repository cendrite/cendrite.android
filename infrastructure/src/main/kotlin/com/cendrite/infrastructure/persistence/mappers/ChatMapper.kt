package com.cendrite.infrastructure.persistence.mappers

import com.cendrite.domain.entities.ChatMember
import com.cendrite.domain.entities.Message
import com.cendrite.domain.enums.ChatPrivileges
import com.cendrite.infrastructure.persistence.schema.Chat
import com.cendrite.infrastructure.persistence.schema.Chat_member
import com.cendrite.domain.aggregates.Chat as DomainChat

internal fun Chat.toDomain(
    members: List<ChatMember> = emptyList(),
    messages: List<Message> = emptyList(),
): DomainChat =
    DomainChat(
        id = id,
        members = members,
        messages = messages,
        groupName = group_name,
        messageTtl = message_ttl,
        muted = muted,
        muteTimer = mute_timer,
        listed = listed,
    )

internal fun Chat_member.toDomain(connectionIds: List<String>): ChatMember =
    ChatMember(
        id = id,
        chatId = chat_id,
        privilege = ChatPrivileges.fromValue(privilege.toInt()),
        userTag = user_tag,
        displayName = display_name,
        connectionIds = connectionIds,
        avatarKey = avatar_key,
    )
