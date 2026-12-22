package com.cendrite.domain.encryption

import java.time.Instant

class IdentityCache(
    val encodedAddress: String,
    val identityKeyPublic: ByteArray,
    val trusted: Boolean,
    val timestamp: Instant,
)
