package com.cendrite.domain.encryption

import java.time.Instant

class PinnedAccountKey(
    val userTag: String,
    val accountPublicKey: String,
    val timestamp: Instant,
)
