package com.cendrite.infrastructure.crypto

import cash.z.ecc.android.bip39.Mnemonics
import cash.z.ecc.android.bip39.Mnemonics.MnemonicCode
import cash.z.ecc.android.bip39.Mnemonics.WordCount
import com.cendrite.application.contracts.services.AccountKeyPair
import com.cendrite.application.contracts.services.IAccountKey
import org.bouncycastle.crypto.digests.SHA256Digest
import org.bouncycastle.crypto.generators.HKDFBytesGenerator
import org.bouncycastle.crypto.params.HKDFParameters
import java.util.Base64
import java.util.Locale
import javax.inject.Inject

internal class AccountKey @Inject constructor() : IAccountKey {
    override fun generateRecoveryPhrase(): List<String> = MnemonicCode(WordCount.COUNT_12).use { it.toList() }

    override fun getRecoveryWordlist(): List<String> = Mnemonics.getCachedWords(Locale.ENGLISH.language)

    override fun isValidRecoveryPhrase(words: List<String>): Boolean =
        runCatching { toEntropy(words).fill(0) }.isSuccess

    override fun deriveAccountKey(words: List<String>): AccountKeyPair {
        val entropy = toEntropy(words)
        val seed = ByteArray(Ed25519.SEED_BYTES)

        HKDFBytesGenerator(SHA256Digest()).run {
            init(HKDFParameters(entropy, null, ACCOUNT_KEY_INFO))
            generateBytes(seed, 0, seed.size)
        }

        val publicKey = Ed25519.publicKeyFromSeed(seed)
        val keyPair = AccountKeyPair(publicKey, seed + publicKey)
        seed.fill(0)
        entropy.fill(0)
        return keyPair
    }

    override fun signSignupChallenge(accountKey: AccountKeyPair, challenge: ByteArray): String =
        sign(accountKey, SIGNUP_CONTEXT + challenge)

    override fun signRecoveryChallenge(accountKey: AccountKeyPair, challenge: ByteArray): String =
        sign(accountKey, RECOVERY_CONTEXT + challenge)

    override fun signDeviceApproval(
        accountKey: AccountKeyPair,
        devicePublicKey: ByteArray,
        signalIdentityKey: ByteArray,
    ): String = sign(accountKey, deviceApprovalMessage(accountKey.publicKey, devicePublicKey, signalIdentityKey))

    override fun signAccountRotation(newAccountKey: AccountKeyPair, oldAccountPublicKey: ByteArray): String =
        sign(newAccountKey, accountRotationMessage(oldAccountPublicKey, newAccountKey.publicKey))

    private fun sign(accountKey: AccountKeyPair, message: ByteArray): String =
        Base64.getEncoder().encodeToString(Ed25519.sign(message, accountKey.secretKey))

    private fun toEntropy(words: List<String>): ByteArray =
        MnemonicCode(words.joinToString(" ")).use { phrase ->
            phrase.validate()
            phrase.toEntropy()
        }

    companion object {
        private val ACCOUNT_KEY_INFO = "cendrite-account-v1".toByteArray(Charsets.US_ASCII)
        private val SIGNUP_CONTEXT = "cendrite-signup-v1".toByteArray(Charsets.US_ASCII)
        private val RECOVERY_CONTEXT = "cendrite-recovery-v1".toByteArray(Charsets.US_ASCII)
        private val DEVICE_APPROVAL_CONTEXT = "device-approval-v1".toByteArray(Charsets.US_ASCII)
        private val ACCOUNT_ROTATION_CONTEXT = "account-rotate-v1".toByteArray(Charsets.US_ASCII)

        fun deviceApprovalMessage(
            accountPublicKey: ByteArray,
            devicePublicKey: ByteArray,
            signalIdentityKey: ByteArray,
        ): ByteArray = DEVICE_APPROVAL_CONTEXT + accountPublicKey + devicePublicKey + signalIdentityKey

        fun accountRotationMessage(oldAccountPublicKey: ByteArray, newAccountPublicKey: ByteArray): ByteArray =
            ACCOUNT_ROTATION_CONTEXT + oldAccountPublicKey + newAccountPublicKey
    }
}
