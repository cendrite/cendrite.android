package com.cendrite.infrastructure.services

import com.cendrite.application.contracts.repositories.IDeviceRepository
import com.cendrite.application.contracts.services.DeviceKeys
import com.cendrite.application.contracts.services.INonceSigner
import com.cendrite.infrastructure.crypto.AccountKey
import com.cendrite.infrastructure.crypto.Ed25519
import java.security.SecureRandom
import java.util.Base64
import javax.inject.Inject

internal class NonceSigner @Inject constructor(
    private val deviceRepository: IDeviceRepository,
) : INonceSigner {
    override suspend fun signNonce(nonce: String): String = sign(AUTH_CONTEXT + fromBase64(nonce))

    override suspend fun signDeviceApproval(
        accountPublicKey: String,
        devicePublicKey: String,
        signalIdentityKey: String,
    ): String = sign(
        AccountKey.deviceApprovalMessage(
            fromBase64(accountPublicKey),
            fromBase64(devicePublicKey),
            fromBase64(signalIdentityKey),
        ),
    )

    override suspend fun signAccountRotation(oldAccountPublicKey: String, newAccountPublicKey: String): String =
        sign(AccountKey.accountRotationMessage(fromBase64(oldAccountPublicKey), fromBase64(newAccountPublicKey)))

    override fun generateDeviceKeys(): DeviceKeys {
        val seed = ByteArray(Ed25519.SEED_BYTES).also { SecureRandom().nextBytes(it) }
        val publicKey = Ed25519.publicKeyFromSeed(seed)

        return DeviceKeys(toBase64(publicKey), toBase64(seed + publicKey))
    }

    private suspend fun sign(message: ByteArray): String {
        val device = deviceRepository.get() ?: error("Device or private key not found")

        return toBase64(Ed25519.sign(message, fromBase64(device.privateKey)))
    }

    private fun toBase64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    private fun fromBase64(value: String): ByteArray = Base64.getDecoder().decode(value)

    private companion object {
        val AUTH_CONTEXT = "cendrite-auth-v1".toByteArray(Charsets.US_ASCII)
    }
}
