package com.cendrite.domain.protocol

import com.cendrite.domain.enums.ChatPrivileges
import kotlinx.serialization.Serializable

@Serializable
class GroupMemberRef(
    val userTag: String,
    val displayName: String,
    val privilege: ChatPrivileges,
    val avatarKey: String?,
    val writeKeys: List<String>,
    val inviteKeys: List<String>,
    val connectionIds: List<String>,
)
