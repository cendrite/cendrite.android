package com.cendrite.domain.entities

import com.cendrite.domain.enums.ChatPrivileges

class ChatMember(
    val id: String,
    val chatId: String,
    val privilege: ChatPrivileges,
    val userTag: String,
    val displayName: String,
    val connectionIds: List<String> = emptyList(),
    val avatarKey: String? = null,
)
