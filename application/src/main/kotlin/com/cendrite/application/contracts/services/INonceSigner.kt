package com.cendrite.application.contracts.services

interface INonceSigner {
    suspend fun signNonce(nonce: String): String

    fun generateDeviceKeys(): DeviceKeys

    suspend fun signDeviceApproval(accountPublicKey: String, devicePublicKey: String, signalIdentityKey: String): String

    suspend fun signAccountRotation(oldAccountPublicKey: String, newAccountPublicKey: String): String
}
