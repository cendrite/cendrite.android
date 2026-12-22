package com.cendrite.domain.entities

import com.cendrite.domain.protocol.GroupStrapPayload
import com.cendrite.domain.protocol.KeyGrant
import kotlinx.serialization.Serializable

@Serializable
class PendingGroupStart(
    val straps: Map<String, GroupStrapPayload>,
    val payload: String,
    val signature: String,
    val hash: String,
    val invites: List<KeyGrant>,
)
