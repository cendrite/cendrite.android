package com.cendrite.application.contracts.providers

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
class VerifyNonceResponse(
    val jwt: String,
    @Contextual val expiresAt: Instant,
    val tokenResponses: List<String> = emptyList(),
)
