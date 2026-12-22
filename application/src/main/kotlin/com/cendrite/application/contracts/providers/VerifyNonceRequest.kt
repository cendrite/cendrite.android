package com.cendrite.application.contracts.providers

import kotlinx.serialization.Serializable

@Serializable
class VerifyNonceRequest(
    val userId: String,
    val deviceId: String,
    val nonceId: String,
    val nonce: String,
    val announce: Boolean,
    val tokenRequests: List<String>,
)
