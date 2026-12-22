package com.cendrite.domain.encryption

class GroupWriteKey(
    val groupId: String,
    val publicKey: ByteArray,
    val privateKey: ByteArray,
    val isInvite: Boolean = false,
)
