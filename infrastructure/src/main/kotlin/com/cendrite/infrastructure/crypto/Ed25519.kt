package com.cendrite.infrastructure.crypto

import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters
import org.bouncycastle.crypto.signers.Ed25519Signer

internal object Ed25519 {
    const val SEED_BYTES = 32

    fun publicKeyFromSeed(seed: ByteArray): ByteArray = Ed25519PrivateKeyParameters(seed).generatePublicKey().encoded

    fun sign(message: ByteArray, secretKey: ByteArray): ByteArray {
        val signer = Ed25519Signer()
        signer.init(true, Ed25519PrivateKeyParameters(secretKey, 0))
        signer.update(message, 0, message.size)
        return signer.generateSignature()
    }
}
