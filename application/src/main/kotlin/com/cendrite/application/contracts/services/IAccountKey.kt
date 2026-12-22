package com.cendrite.application.contracts.services

interface IAccountKey {
    fun generateRecoveryPhrase(): List<String>

    fun getRecoveryWordlist(): List<String>

    fun isValidRecoveryPhrase(words: List<String>): Boolean

    fun deriveAccountKey(words: List<String>): AccountKeyPair

    fun signSignupChallenge(accountKey: AccountKeyPair, challenge: ByteArray): String

    fun signRecoveryChallenge(accountKey: AccountKeyPair, challenge: ByteArray): String

    fun signDeviceApproval(accountKey: AccountKeyPair, devicePublicKey: ByteArray, signalIdentityKey: ByteArray): String

    fun signAccountRotation(newAccountKey: AccountKeyPair, oldAccountPublicKey: ByteArray): String
}
