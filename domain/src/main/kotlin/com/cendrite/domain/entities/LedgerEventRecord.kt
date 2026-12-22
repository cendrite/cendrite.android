package com.cendrite.domain.entities

import com.cendrite.domain.enums.LedgerEventStatus
import com.cendrite.domain.protocol.KeyGrant

class LedgerEventRecord(
    val groupId: String,
    val version: Long,
    val previousHash: ByteArray,
    val payload: ByteArray,
    val writeKeyPublic: ByteArray,
    val signature: ByteArray,
    val hash: ByteArray,
    val keysAdded: List<String> = emptyList(),
    val invitesAdded: List<KeyGrant> = emptyList(),
    val keysRemoved: List<String> = emptyList(),
    val rolesChanged: List<KeyGrant> = emptyList(),
    val status: LedgerEventStatus = LedgerEventStatus.Applied,
    val rejectReason: String? = null,
    val verifiedAuthor: String? = null,
)
