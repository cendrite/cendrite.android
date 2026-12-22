package com.cendrite.domain.encryption

class GroupEpochKey(
    val groupId: String,
    val epoch: Long,
    val key: ByteArray,
)
