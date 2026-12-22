package com.cendrite.domain.encryption

class PendingGroupWriteKey(
    val groupId: String,
    val publicKey: ByteArray,
    val privateKey: ByteArray,
)
