package com.cendrite.application.contracts.providers

import java.time.Instant

class CreatePreKeyBundleRequest(
    val accessKey: String,
    val identityKey: String,
    val registrationId: Long,
    val signedPreKeyId: Long,
    val signedPreKeyPublic: String,
    val signedPreKeySignature: String,
    val signedPreKeyTimestamp: Instant,
    val preKeys: List<PublicPreKey>,
    val kyberPreKeyId: Long,
    val kyberPreKeyPublic: String,
    val kyberPreKeySignature: String,
)
