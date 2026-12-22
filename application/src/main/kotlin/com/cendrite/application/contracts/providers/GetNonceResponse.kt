package com.cendrite.application.contracts.providers

import kotlinx.serialization.Serializable

@Serializable
class GetNonceResponse(
    val nonceId: String,
    val deviceId: String,
    val nonceValue: String,
)
