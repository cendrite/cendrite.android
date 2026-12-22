package com.cendrite.application.contracts.services

import com.cendrite.domain.common.Result
import com.cendrite.domain.encryption.EcPreKey

interface IKeyGenerator {
    fun generateIdentity(): SignalIdentity

    suspend fun generateKeyBundle(connectionId: String, identity: SignalIdentity): Result<Unit>

    fun generatePreKeys(startId: Long, count: Int): List<EcPreKey>
}
