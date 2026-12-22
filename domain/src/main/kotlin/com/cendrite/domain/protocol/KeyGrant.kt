package com.cendrite.domain.protocol

import com.cendrite.domain.enums.WriteKeyRole
import kotlinx.serialization.Serializable

@Serializable
class KeyGrant(
    val publicKey: String,
    val role: WriteKeyRole,
)
