package com.cendrite.application.contracts.providers

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
class CreatePreKeyBundleRequest(
    val accessKey: String,
    val identityKey: String,
    val registrationId: Long,
    val signedPreKeyId: Long,
    val signedPreKeyPublic: String,
    val signedPreKeySignature: String,
    @Contextual val signedPreKeyTimestamp: Instant,
    val preKeys: List<PublicPreKey>,
    val kyberPreKeyId: Long,
    val kyberPreKeyPublic: String,
    val kyberPreKeySignature: String,
)
