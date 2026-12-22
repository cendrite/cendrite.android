package com.cendrite.domain.encryption

import java.time.Instant

class SignedPreKey(
    val keyId: Long,
    val publicKey: ByteArray,
    val privateKey: ByteArray,
    val signature: ByteArray,
    val createdAt: Instant,
)
