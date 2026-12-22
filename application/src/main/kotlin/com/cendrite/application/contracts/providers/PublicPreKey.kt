package com.cendrite.application.contracts.providers

import kotlinx.serialization.Serializable

@Serializable
class PublicPreKey(
    val keyId: Long,
    val publicKey: String,
)
