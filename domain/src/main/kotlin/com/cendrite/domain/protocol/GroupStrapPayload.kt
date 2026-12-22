package com.cendrite.domain.protocol

import kotlinx.serialization.Serializable

@Serializable
class GroupStrapPayload(
    val groupId: String,
    val groupName: String?,
    val version: Long,
    val headHash: String,
    val epochKeys: List<String>,
    val inviteKeyPrivate: String,
    val members: List<GroupMemberRef>,
)
