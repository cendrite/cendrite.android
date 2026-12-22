package com.cendrite.domain.aggregates

import com.cendrite.domain.entities.ChatMember
import com.cendrite.domain.entities.Message

class Chat(
    val id: String,
    val members: List<ChatMember>,
    val messages: List<Message>,
    val groupName: String? = null,
    val messageTtl: Long? = 0,
    val muted: Boolean = false,
    val muteTimer: Long? = null,
    val listed: Boolean = true,
)
