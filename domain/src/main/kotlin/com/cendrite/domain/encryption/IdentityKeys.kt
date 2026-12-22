package com.cendrite.domain.encryption

class IdentityKeys(
    val id: Long,
    val registrationId: Long,
    val identityKeyPublic: ByteArray,
    val identityKeyPrivate: ByteArray,
)
