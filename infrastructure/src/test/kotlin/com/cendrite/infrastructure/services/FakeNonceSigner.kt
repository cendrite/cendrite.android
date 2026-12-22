package com.cendrite.infrastructure.services

import com.cendrite.application.contracts.services.DeviceKeys
import com.cendrite.application.contracts.services.INonceSigner

internal class FakeNonceSigner : INonceSigner {
    override suspend fun signNonce(nonce: String): String = "signed-$nonce"

    override fun generateDeviceKeys(): DeviceKeys = error("Not used")

    override suspend fun signDeviceApproval(
        accountPublicKey: String,
        devicePublicKey: String,
        signalIdentityKey: String,
    ): String = error("Not used")

    override suspend fun signAccountRotation(oldAccountPublicKey: String, newAccountPublicKey: String): String =
        error("Not used")
}
